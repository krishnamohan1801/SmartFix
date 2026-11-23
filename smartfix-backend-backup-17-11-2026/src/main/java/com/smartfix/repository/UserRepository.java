
package com.smartfix.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import com.smartfix.entity.User;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Integer> 
{
	List<User> findByRole(String role);
	boolean existsByEmail(String email);

	Optional<User> findByEmail(String email);
	Optional<User> findByEmailIgnoreCase(String email);
}


