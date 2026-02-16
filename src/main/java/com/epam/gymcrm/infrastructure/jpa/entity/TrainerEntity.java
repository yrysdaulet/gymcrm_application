package com.epam.gymcrm.infrastructure.jpa.entity;

import com.epam.gymcrm.domain.model.TrainingType;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "trainers")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TrainerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_trainers_users"))
    private UserEntity user;

    @Enumerated(EnumType.STRING)
    @Column(name = "specialization", nullable = false, length = 30)
    private TrainingType specialization;
    @ManyToMany(mappedBy = "trainers")
    private Set<TraineeEntity> trainees = new HashSet<>();


}