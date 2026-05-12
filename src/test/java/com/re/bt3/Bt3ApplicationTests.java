package com.re.bt3;

import static org.assertj.core.api.Assertions.assertThat;

import com.re.bt3.model.Prescription;
import com.re.bt3.model.PrescriptionDetail;
import jakarta.persistence.EntityManager;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class Bt3ApplicationTests {

    @Autowired
    private EntityManager entityManager;

    @Test
    void contextLoads() {
    }

    @Test
    void savingPrescriptionCascadesDetails() {
        Prescription prescription = new Prescription("Nguyen Van A", LocalDate.now());
        prescription.addDetail(new PrescriptionDetail("Paracetamol", 10, "500mg"));
        prescription.addDetail(new PrescriptionDetail("Vitamin C", 20, "1000mg"));

        entityManager.persist(prescription);
        entityManager.flush();
        entityManager.clear();

        Prescription saved = entityManager.find(Prescription.class, prescription.getId());

        assertThat(saved).isNotNull();
        assertThat(saved.getDetails()).hasSize(2);
    }

    @Test
    void detailsAreLoadedLazily() {
        Prescription prescription = new Prescription("Nguyen Van C", LocalDate.now());
        prescription.addDetail(new PrescriptionDetail("Loratadine", 5, "10mg"));

        entityManager.persist(prescription);
        entityManager.flush();
        entityManager.clear();

        Prescription saved = entityManager.find(Prescription.class, prescription.getId());

        assertThat(entityManager.getEntityManagerFactory()
                .getPersistenceUnitUtil()
                .isLoaded(saved, "details")).isFalse();
        assertThat(saved.getDetails()).hasSize(1);
        assertThat(entityManager.getEntityManagerFactory()
                .getPersistenceUnitUtil()
                .isLoaded(saved, "details")).isTrue();
    }

    @Test
    void deletingPrescriptionRemovesDetails() {
        Prescription prescription = new Prescription("Nguyen Van B", LocalDate.now());
        PrescriptionDetail detail = new PrescriptionDetail("Amoxicillin", 15, "250mg");
        prescription.addDetail(detail);

        entityManager.persist(prescription);
        entityManager.flush();

        Long prescriptionId = prescription.getId();
        Long detailId = detail.getId();
        entityManager.clear();

        Prescription saved = entityManager.find(Prescription.class, prescriptionId);
        entityManager.remove(saved);
        entityManager.flush();
        entityManager.clear();

        assertThat(entityManager.find(Prescription.class, prescriptionId)).isNull();
        assertThat(entityManager.find(PrescriptionDetail.class, detailId)).isNull();
    }
}
