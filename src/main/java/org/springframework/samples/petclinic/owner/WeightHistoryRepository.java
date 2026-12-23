package org.springframework.samples.petclinic.owner;

import java.util.List;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class WeightHistoryRepository {

    @PersistenceContext
    private EntityManager em;

    @Transactional
    public void save(WeightHistory weightHistory) {
        if (weightHistory.getId() == null) {
            this.em.persist(weightHistory);
        } else {
            this.em.merge(weightHistory);
        }
    }

    public WeightHistory findById(Integer id) {
        return this.em.find(WeightHistory.class, id);
    }

    @Transactional
    public void delete(WeightHistory weightHistory) {
        if (weightHistory != null) {
            this.em.remove(this.em.contains(weightHistory) ? weightHistory : this.em.merge(weightHistory));
        }
    }

    public List<WeightHistory> findByPetIdOrderByDateAscIdAsc(Integer petId) {
        return this.em.createQuery(
                "SELECT w FROM WeightHistory w WHERE w.pet.id = :petId ORDER BY w.measurementDate ASC, w.id ASC",
                WeightHistory.class)
                .setParameter("petId", petId)
                .getResultList();
    }
}