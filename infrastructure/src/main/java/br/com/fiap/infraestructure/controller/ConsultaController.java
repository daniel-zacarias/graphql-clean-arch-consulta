package br.com.fiap.infraestructure.controller;

import br.com.fiap.application.consulta.retrive.list.usuario.GetConsultaByUsuarioIdUseCase;
import br.com.fiap.application.consulta.retrive.list.usuario.ListConsultaOutput;
import br.com.fiap.application.usuario.retrieve.get.GetUsuarioByIdUseCase;
import br.com.fiap.application.usuario.retrieve.get.UsuarioOutput;
import br.com.fiap.infraestructure.consulta.model.ConsultaResponse;
import br.com.fiap.infraestructure.consulta.presenter.ConsultaGraphPresenter;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ConsultaController {

    private final GetConsultaByUsuarioIdUseCase consultaUseCase;
    private final GetUsuarioByIdUseCase usuarioUseCase;

    public ConsultaController(GetConsultaByUsuarioIdUseCase consultaUseCase,
                              GetUsuarioByIdUseCase usuarioUseCase) {
        this.consultaUseCase = consultaUseCase;
        this.usuarioUseCase = usuarioUseCase;
    }


    @QueryMapping
    public List<ConsultaResponse> consultasPorUsuario(@Argument("usuarioId") String usuarioId) {
        List<ConsultaResponse> response = new ArrayList<>();
        List<ListConsultaOutput> consultaResponses = consultaUseCase.execute(usuarioId);

        for (ListConsultaOutput consultaOutput : consultaResponses) {
            UsuarioOutput paciente = usuarioUseCase.execute(consultaOutput.pacienteId().getValue());
            UsuarioOutput medico = usuarioUseCase.execute(consultaOutput.medicoId().getValue());
            response.add(ConsultaGraphPresenter.consultaResponse(consultaOutput, paciente, medico));
        }

        return response;
    }
}