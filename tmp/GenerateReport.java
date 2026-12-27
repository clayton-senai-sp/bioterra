import br.com.bioterra.BioTerraApplication;
import br.com.bioterra.dto.RelatorioFiltro;
import br.com.bioterra.service.RelatorioPdfService;
import br.com.bioterra.service.RelatorioService;
import org.springframework.boot.SpringApplication;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;

public class GenerateReport {
    public static void main(String[] args) throws Exception {
        SpringApplication app = new SpringApplication(BioTerraApplication.class);
        app.setDefaultProperties(Map.of("spring.main.web-application-type", "none"));
        try (var context = app.run()) {
            RelatorioFiltro filtro = new RelatorioFiltro();
            filtro.setInicio(LocalDate.of(2026, 7, 1));
            filtro.setFim(LocalDate.of(2026, 10, 31));
            var resultado = context.getBean(RelatorioService.class).gerar(filtro);
            byte[] pdf = context.getBean(RelatorioPdfService.class).gerar(
                    filtro, resultado, "gestora", "Todos os empreendimentos", "Todos os contratos");
            Path destino = Path.of("output", "pdf", "relatorio-bioterra-validacao.pdf");
            Files.createDirectories(destino.getParent());
            Files.write(destino, pdf);
        }
    }
}
