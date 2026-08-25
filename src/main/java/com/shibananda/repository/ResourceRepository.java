package com.shibananda.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.shibananda.entity.Resource;

public interface ResourceRepository extends JpaRepository<Resource, Long>{

	//we don't need unnecessary custom methods here.Bcz
	//JpaRepository already gives us:
	
	//save()
	//findAll()
	//findById()
	//existsById()
	//deleteById()
	//count()
}
