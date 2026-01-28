package com.example.springai.faq.repository;


import com.example.springai.faq.entity.Faq;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

public interface FaqRepository extends CrudRepository<Faq, Long> {
  @Query(value = """
        SELECT * FROM faq 
        WHERE question &@~ :keyword 
           OR answer &@~ :keyword
        """, nativeQuery = true)
  List<Faq> searchByKeyword(@Param("keyword") String keyword);
}
