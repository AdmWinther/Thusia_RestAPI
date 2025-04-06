package com.Thusia.RestAPI.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.Thusia.RestAPI.Entitys.Registered;

@Repository
public interface RegisteredRepository extends JpaRepository<Registered, Integer> {
    // You can define custom query methods here if needed
}