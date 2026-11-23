
package com.smartfix;

//import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.context.annotation.Bean;

/*import com.smartfix.repository.DepartmentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import com.smartfix.repository.UserRepository;
import com.smartfix.entity.User;
import java.util.List;
*/



@SpringBootApplication
public class SmartfixBackendApplication 
{

    public static void main(String[] args) 
    {
        SpringApplication.run(SmartfixBackendApplication.class, args);
    }

    
    
    
    
    
    
   /* @Bean
    CommandLineRunner hashExistingPasswords(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        return args -> {

            List<User> users = userRepository.findAll();

            for (User user : users) {

                if (user.getPassword() != null
                        && !user.getPassword().startsWith("$2")) {

                    user.setPassword(
                            passwordEncoder.encode(user.getPassword())
                    );

                    userRepository.save(user);
                }
            }

            System.out.println("Existing passwords hashed successfully.");
        };
    }
    */
    
    /*@Bean
    CommandLineRunner testDepartments(DepartmentRepository departmentRepository) 
    {
        return args -> 
        {
        	
            System.out.println("\n===== SMARTFIX DEPARTMENTS =====");

            departmentRepository.findAll().forEach(department -> 
            {System.out.println(department.getId() + " - " + department.getName());}
            );

            System.out.println("================================\n");
        };
    }*/
}

