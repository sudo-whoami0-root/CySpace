package onetoone.Laptops;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

/**
 * 
 * @author Vivek Bengre
 * 
 */ 

public interface LaptopRepository extends JpaRepository<Laptop, Long> {
    Laptop findById(int id);

    //added by aariv patel
    Laptop findLaptopByCpuCores(int cores);

    Laptop findByRam(int ram);


    @Transactional
    void deleteById(int id);
}
