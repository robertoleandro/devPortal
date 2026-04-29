package com.avazzy.devPortal.service;

import com.avazzy.devPortal.entity.ApiRegistration;
import com.avazzy.devPortal.repository.ApiRegistryRepository;
import com.avazzy.devPortal.service.ApiRegistryService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ApiRegistryServiceTest {

    @Mock
    private ApiRegistryRepository repository;

    @InjectMocks
    private ApiRegistryService service;

    @Test
    @DisplayName("Deve salvar um novo registro de API com sucesso")
    void deveSalvarRegistroComSucesso() {
        // GIVEN (Dado que...)
        ApiRegistration api = new ApiRegistration("Hybris", "Login API",
                "https://auth.local", LocalDate.now(), "ACTIVE");

        // Configuramos o mock para retornar a própria API quando o método save for chamado
        when(repository.save(any(ApiRegistration.class))).thenReturn(api);

        // WHEN (Quando...)
        ApiRegistration resultado = service.save(api);

        // THEN (Então...)
        assertThat(resultado).isNotNull();
        assertThat(resultado.getSystemName()).isEqualTo("Hybris");

        // Verifica se o método save do repositório foi chamado exatamente 1 vez
        verify(repository, times(1)).save(any(ApiRegistration.class));
    }

    @Test
    @DisplayName("Deve retornar uma lista de registros de API com sucesso")
    void deveRetornarRegistroComSucesso() {

        ApiRegistration api = new ApiRegistration("Hybris", "Login API",
                "https://auth.local", LocalDate.now(), "ACTIVE");

        when(repository.findAll()).thenReturn(List.of(api));

        //WHEN
        List<ApiRegistration> all = service.findAll();

        //THEN
        assertThat(all).isNotNull();
        assertThat(all.size()).isEqualTo(1);
        verify(repository, times(1)).findAll();

    }
}

