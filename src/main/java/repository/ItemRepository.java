package repository;

import model.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ItemRepository extends JpaRepository<Item, Long> {
    Page<Item> findByCategoryId(Long categoryId, Pageable pageable);
    
    // Anti-N+1 query variant (use with USE_JOIN_FETCH env flag)
    @Query("SELECT i FROM Item i JOIN FETCH i.category WHERE i.category.id = :cid")
    Page<Item> findByCategoryIdWithJoinFetch(@Param("cid") Long categoryId, Pageable pageable);
}