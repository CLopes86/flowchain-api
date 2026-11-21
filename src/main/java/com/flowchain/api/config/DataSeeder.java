package com.flowchain.api.config;

// CommandLineRunner — interface do Spring Boot: o método run()
// é executado UMA VEZ, logo a seguir ao arranque da aplicação,
// já com o contentor montado e a ligação à BD pronta.
import org.springframework.boot.CommandLineRunner;

// @Component — marca a classe como um bean gerido pelo Spring.
// É a anotação "genérica" da família: @Service, @Repository e
// @RestController são especializações dela.
import org.springframework.stereotype.Component;

// A interface do codificador de passwords (o bean BCrypt que criámos)
import org.springframework.security.crypto.password.PasswordEncoder;

import com.flowchain.api.entity.User;
import com.flowchain.api.entity.Role;
import com.flowchain.api.entity.Supplier;
import com.flowchain.api.entity.Product;

import com.flowchain.api.repository.UserRepository;
import com.flowchain.api.repository.SupplierRepository;
import com.flowchain.api.repository.ProductRepository;

/**
 * Cria dados iniciais no arranque da aplicação (data seeding).
 *
 * Resolve o problema do "ovo e galinha": sem utilizadores não há
 * login; sem fornecedores e produtos não há nada para pedir.
 *
 * Tudo é criado só se ainda não existir — pode reiniciar à vontade.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    /**
     * Injeção de dependência por construtor.
     *
     * O Spring vê de que beans esta classe precisa, procura-os no
     * contentor, e passa-os aqui. Nunca escrevemos "new".
     *
     * final → não podem ser substituídos depois de injetados.
     */
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public DataSeeder(UserRepository userRepository,
                      PasswordEncoder passwordEncoder,
                      SupplierRepository supplierRepository,
                      ProductRepository productRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    /**
     * Executado automaticamente após o arranque da aplicação.
     *
     * @Override → implementa o método declarado na interface
     * CommandLineRunner.
     */
    @Override
    public void run(String... args) {

        // ---------- Utilizadores ----------

        String adminEmail = "admin@flowchain.com";

        if (!userRepository.existsByEmail(adminEmail)) {

            User admin = new User();
            admin.setName("Patroa");
            admin.setEmail(adminEmail);

            // A password é transformada em hash BCrypt.
            // O que fica na BD nunca é "admin123", mas sim
            // algo como "$2a$10$N9qo8uLOickgx2ZM..."
            admin.setPasswordHash(passwordEncoder.encode("admin123"));

            admin.setRole(Role.ADMIN);
            // unit fica a null — ADMIN tem visão transversal

            userRepository.save(admin);

            System.out.println(">>> Utilizador ADMIN criado: " + adminEmail);
        }

        String courierEmail = "estafeta@flowchain.com";

        if (!userRepository.existsByEmail(courierEmail)) {

            User courier = new User();
            courier.setName("Estafeta");
            courier.setEmail(courierEmail);
            courier.setPasswordHash(passwordEncoder.encode("estafeta123"));
            courier.setRole(Role.COURIER);

            userRepository.save(courier);

            System.out.println(">>> Utilizador COURIER criado: " + courierEmail);
        }

        // ---------- Dados de referência: fornecedores e produtos ----------

        seedSupplier("Recheio");
        seedSupplier("Beira Sumos");

        seedProduct("Bacalhau", "Peixe", "kg");
        seedProduct("Arroz", "Mercearia", "kg");
        seedProduct("Carvão", "Consumível", "saco");
        seedProduct("Coca-Cola", "Bebida", "cx.");
    }

    /**
     * Cria um fornecedor, se ainda não existir.
     *
     * private → só esta classe usa; é um detalhe interno do seeding.
     *
     * findByName devolve Optional<Supplier>: isEmpty() é true
     * quando a "caixa" está vazia, ou seja, quando não existe.
     */
    private void seedSupplier(String name) {
        if (supplierRepository.findByName(name).isEmpty()) {

            Supplier supplier = new Supplier();
            supplier.setName(name);

            supplierRepository.save(supplier);

            System.out.println(">>> Fornecedor criado: " + name);
        }
    }

    /**
     * Cria um produto, se ainda não existir.
     */
    private void seedProduct(String name, String category, String unitOfMeasure) {
        if (productRepository.findByName(name).isEmpty()) {

            Product product = new Product();
            product.setName(name);
            product.setCategory(category);
            product.setUnitOfMeasure(unitOfMeasure);

            productRepository.save(product);

            System.out.println(">>> Produto criado: " + name);
        }
    }
}