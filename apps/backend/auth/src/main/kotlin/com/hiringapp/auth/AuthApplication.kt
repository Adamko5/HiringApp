package com.hiringapp.auth

import com.hiringapp.auth.persistence.model.UserAccountDbo
import com.hiringapp.auth.persistence.model.UserRoleDbo
import com.hiringapp.auth.persistence.repository.RoleRepository
import com.hiringapp.auth.persistence.repository.UserAccountRepository
import com.hiringapp.auth.persistence.repository.UserRoleRepository
import com.hiringapp.shared.auth.RoleCode
import com.hiringapp.shared.auth.UserAccountStatus
import org.springframework.boot.CommandLineRunner
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Profile
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.UUID

@SpringBootApplication
class AuthApplication {
    @Bean
    @Profile("local")
    fun createInitialData(
        userAccountRepository: UserAccountRepository,
        roleRepository: RoleRepository,
        userRoleRepository: UserRoleRepository,
        passwordEncoder: PasswordEncoder,
    ): CommandLineRunner =
        CommandLineRunner {
            // Create admin user if it doesn't exist
            val adminEmail = "system-admin@hiringapp.example"
            val adminRole = roleRepository.findById(RoleCode.ADMINISTRATOR)
            if (adminRole.isPresent && userAccountRepository.findByEmail(adminEmail) == null) {
                val adminUser =
                    UserAccountDbo(
                        id = UUID.randomUUID(),
                        email = adminEmail,
                        displayName = "System Admin",
                        passwordHash = passwordEncoder.encode("admin123")!!,
                        status = UserAccountStatus.ACTIVE,
                    )
                userAccountRepository.save(adminUser)
                userRoleRepository.save(UserRoleDbo(adminUser, adminRole.get()))
            }

            // Create regular user if it doesn't exist
            val userEmail = "regular-user@hiringapp.example"
            val userRole = roleRepository.findById(RoleCode.CANDIDATE)
            if (userRole.isPresent && userAccountRepository.findByEmail(userEmail) == null) {
                val regularUser =
                    UserAccountDbo(
                        id = UUID.randomUUID(),
                        email = userEmail,
                        displayName = "Regular User",
                        passwordHash = passwordEncoder.encode("user123")!!,
                        status = UserAccountStatus.ACTIVE,
                    )
                userAccountRepository.save(regularUser)
                userRoleRepository.save(UserRoleDbo(regularUser, userRole.get()))
            }
        }
}

fun main(args: Array<String>) {
    runApplication<AuthApplication>(*args)
}
