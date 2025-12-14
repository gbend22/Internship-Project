package com.example.internship_project.repositories;

import com.example.internship_project.model.entity.Road;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface RoadRepository extends JpaRepository<Road, UUID> {
}
