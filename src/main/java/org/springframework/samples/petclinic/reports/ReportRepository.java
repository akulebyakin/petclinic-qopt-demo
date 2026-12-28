package org.springframework.samples.petclinic.reports;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

/**
 * Queries of the reports.
 */
interface ReportRepository extends JpaRepository<ReportVisit, Integer> {

	@Query(value = "select o.id from owners o order by o.id limit ?1 offset ?2", nativeQuery = true)
	List<Integer> ownerIds(int limit, int offset);

	@Query(value = "select count(*) from pets p where p.owner_id = ?1", nativeQuery = true)
	long petCount(Integer ownerId);

	@Query(value = "select o.id, o.first_name, o.last_name, o.city from owners o where o.telephone = ?1",
			nativeQuery = true)
	List<Object[]> ownersByTelephone(String telephone);

	@Query(value = "select o.id, o.first_name, o.last_name, o.city from owners o where lower(o.last_name) = lower(?1)",
			nativeQuery = true)
	List<Object[]> ownersByName(String lastName);

	@Query(value = "select t.id, t.name from types t order by t.name", nativeQuery = true)
	List<Object[]> petTypes();

	@Query(value = "select i.id, i.issued_on, i.amount from invoices i where i.visit_id = ?1", nativeQuery = true)
	List<Object[]> invoices(int visitId);

	Page<ReportVisit> findAllByOrderByIdAsc(Pageable pageable);

	List<ReportVisit> findByDateAfterOrderByDateAsc(LocalDate from);

}
