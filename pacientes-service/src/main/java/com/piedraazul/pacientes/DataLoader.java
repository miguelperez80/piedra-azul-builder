package com.piedraazul.pacientes;

import com.piedraazul.pacientes.entity.Paciente;
import com.piedraazul.pacientes.repository.PacienteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Carga datos de prueba al iniciar la aplicación.
 * Solo para desarrollo/demo — remover en producción.
 */
@Component
public class DataLoader implements CommandLineRunner {

    private final PacienteRepository repo;

    public DataLoader(PacienteRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() == 0) {
            repo.save(new Paciente("Laura", "Rodríguez", "1061000001",
                    "3100001111", "F", "1990-05-12", "laura@correo.com"));
            repo.save(new Paciente("Carlos", "Muñoz", "1061000002",
                    "3100002222", "M", "1985-08-20", "carlos@correo.com"));
            repo.save(new Paciente("María", "Gómez", "1061000003",
                    "3100003333", "F", "2000-01-30", "maria@correo.com"));
            System.out.println("[PacientesService] Datos de prueba cargados.");
        }
    }
}
