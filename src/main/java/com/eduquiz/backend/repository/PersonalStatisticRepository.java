package com.eduquiz.backend.repository;

import com.eduquiz.backend.entity.PersonalStatistic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PersonalStatisticRepository extends JpaRepository<PersonalStatistic, Integer> {

    // PersonalStatistic basierend auf der Benutzer-ID abrufen
    PersonalStatistic findByUser_UserId(int userId);
}
