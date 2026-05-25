package com.pge.rider.modules.ride.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.pge.rider.modules.client.domain.ClientProfile;
import com.pge.rider.modules.driver.domain.DriverProfile;
import com.pge.rider.modules.ride.domain.Ride;
import com.pge.rider.modules.ride.domain.RideStatus;
import com.pge.rider.modules.ride.dto.CreateRideRequest;
import com.pge.rider.modules.ride.dto.RideResponse;
import com.pge.rider.modules.ride.event.RideEvent;
import com.pge.rider.modules.ride.event.RideEventProducer;
import com.pge.rider.modules.ride.repository.RideRepository;
import com.pge.rider.modules.user.domain.User;
import com.pge.rider.modules.user.repository.UserRepository;
import com.pge.rider.shared.exception.BusinessException;
import com.pge.rider.shared.exception.ResourceNotFoundException;

@ExtendWith(MockitoExtension.class)
class RideServiceTest {

    @Mock
    private RideRepository rideRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private RideEventProducer eventProducer;

    @Mock
    private RideStatusCache statusCache;

    @InjectMocks
    private RideService rideService;

    private User client;
    private User driver;

    @BeforeEach
    void setUp() {
        client = User.builder().id(1L).nome("Cliente Teste").email("c@x.com").build();
        client.setClientProfile(ClientProfile.builder().userId(1L).user(client).build());

        driver = User.builder().id(2L).nome("Motorista Teste").email("m@x.com").build();
        driver.setDriverProfile(DriverProfile.builder()
                .userId(2L).user(driver).cnh("123").ativo(true).build());
    }

    @Test
    @DisplayName("createRide deve persistir e publicar RIDE_CREATED quando cliente válido")
    void createRideHappyPath() {
        CreateRideRequest req = new CreateRideRequest(1L, "Rua A", "Rua B");

        when(userRepository.findById(1L)).thenReturn(Optional.of(client));
        when(rideRepository.save(any(Ride.class))).thenAnswer(inv -> {
            Ride r = inv.getArgument(0);
            r.setId(99L);
            return r;
        });

        RideResponse response = rideService.createRide(req);

        assertThat(response.id()).isEqualTo(99L);
        assertThat(response.status()).isEqualTo(RideStatus.PENDING);
        assertThat(response.clientUserId()).isEqualTo(1L);
        verify(eventProducer).publish(any(RideEvent.class));
    }

    @Test
    @DisplayName("createRide deve lançar ResourceNotFound quando user não existe")
    void createRideUserNotFound() {
        CreateRideRequest req = new CreateRideRequest(999L, "A", "B");
        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> rideService.createRide(req))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("999");
        verify(eventProducer, never()).publish(any());
    }

    @Test
    @DisplayName("createRide deve lançar BusinessException quando user não é cliente")
    void createRideUserNotClient() {
        CreateRideRequest req = new CreateRideRequest(2L, "A", "B");
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));

        assertThatThrownBy(() -> rideService.createRide(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não é cliente");
        verify(rideRepository, never()).save(any());
        verify(eventProducer, never()).publish(any());
    }

    @Test
    @DisplayName("acceptRide deve vincular motorista, salvar no cache e publicar evento")
    void acceptRideHappyPath() {
        Ride pending = Ride.builder()
                .id(10L).client(client).status(RideStatus.PENDING)
                .origem("A").destino("B").build();

        when(rideRepository.findById(10L)).thenReturn(Optional.of(pending));
        when(userRepository.findById(2L)).thenReturn(Optional.of(driver));
        when(rideRepository.save(any(Ride.class))).thenAnswer(inv -> inv.getArgument(0));

        RideResponse response = rideService.acceptRide(10L, 2L);

        assertThat(response.status()).isEqualTo(RideStatus.IN_PROGRESS);
        assertThat(response.driverUserId()).isEqualTo(2L);
        verify(statusCache).save(any(RideResponse.class));
        verify(eventProducer).publish(any(RideEvent.class));
    }

    @Test
    @DisplayName("acceptRide deve falhar com 409 quando ride já IN_PROGRESS")
    void acceptRideAlreadyAccepted() {
        Ride inProgress = Ride.builder()
                .id(10L).client(client).status(RideStatus.IN_PROGRESS)
                .origem("A").destino("B").build();
        when(rideRepository.findById(10L)).thenReturn(Optional.of(inProgress));

        assertThatThrownBy(() -> rideService.acceptRide(10L, 2L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não pode ser aceita");
        verify(rideRepository, never()).save(any());
    }

    @Test
    @DisplayName("acceptRide deve falhar quando user não é motorista")
    void acceptRideNotDriver() {
        Ride pending = Ride.builder()
                .id(10L).client(client).status(RideStatus.PENDING)
                .origem("A").destino("B").build();
        when(rideRepository.findById(10L)).thenReturn(Optional.of(pending));
        when(userRepository.findById(1L)).thenReturn(Optional.of(client));

        assertThatThrownBy(() -> rideService.acceptRide(10L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não é motorista");
    }

    @Test
    @DisplayName("completeRide deve falhar quando outro motorista tenta finalizar")
    void completeRideWrongDriver() {
        User otherDriver = User.builder().id(3L).nome("Outro").email("o@x.com").build();
        Ride inProgress = Ride.builder()
                .id(10L).client(client).driver(driver).status(RideStatus.IN_PROGRESS)
                .origem("A").destino("B").build();
        when(rideRepository.findById(10L)).thenReturn(Optional.of(inProgress));

        assertThatThrownBy(() -> rideService.completeRide(10L, otherDriver.getId()))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não pode operar");
    }

    @Test
    @DisplayName("completeRide deve mudar status, evict cache e publicar")
    void completeRideHappyPath() {
        Ride inProgress = Ride.builder()
                .id(10L).client(client).driver(driver).status(RideStatus.IN_PROGRESS)
                .origem("A").destino("B").build();
        when(rideRepository.findById(10L)).thenReturn(Optional.of(inProgress));
        when(rideRepository.save(any(Ride.class))).thenAnswer(inv -> inv.getArgument(0));

        RideResponse response = rideService.completeRide(10L, 2L);

        assertThat(response.status()).isEqualTo(RideStatus.COMPLETED);
        verify(statusCache).evict(10L);
        verify(eventProducer).publish(any(RideEvent.class));
    }

    @Test
    @DisplayName("getRideById prioriza Redis quando presente")
    void getRideByIdFromCache() {
        RideResponse cached = RideResponse.builder()
                .id(10L).status(RideStatus.IN_PROGRESS).build();
        when(statusCache.find(10L)).thenReturn(Optional.of(cached));

        RideResponse response = rideService.getRideById(10L);

        assertThat(response).isSameAs(cached);
        verify(rideRepository, never()).findById(anyLong());
    }

    @Test
    @DisplayName("getRideById cai no banco quando cache vazio")
    void getRideByIdFromDb() {
        Ride ride = Ride.builder()
                .id(10L).client(client).status(RideStatus.PENDING)
                .origem("A").destino("B").build();
        when(statusCache.find(10L)).thenReturn(Optional.empty());
        when(rideRepository.findById(10L)).thenReturn(Optional.of(ride));

        RideResponse response = rideService.getRideById(10L);

        assertThat(response.id()).isEqualTo(10L);
        verify(rideRepository, times(1)).findById(10L);
    }
}
