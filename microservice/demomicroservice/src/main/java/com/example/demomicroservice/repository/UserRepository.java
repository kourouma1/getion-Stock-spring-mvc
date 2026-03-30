package com.example.demomicroservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import com.example.demomicroservice.Entity.UserEntity;

@RepositoryRestResource
public interface UserRepository extends JpaRepository<UserEntity,Integer> {

}
