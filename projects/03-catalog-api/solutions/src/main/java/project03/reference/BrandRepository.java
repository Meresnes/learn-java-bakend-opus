package project03.reference;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/** Репозиторий брендов. */
public interface BrandRepository extends JpaRepository<Brand, Long> {

    /** Бренд с точно таким названием. */
    Optional<Brand> findByName(String name);
}
