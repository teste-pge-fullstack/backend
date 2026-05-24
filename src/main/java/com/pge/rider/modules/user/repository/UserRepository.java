package com.pge.rider.modules.user.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pge.rider.modules.user.domain.User;

public interface UserRepository extends JpaRepository<User, Long> {

}
