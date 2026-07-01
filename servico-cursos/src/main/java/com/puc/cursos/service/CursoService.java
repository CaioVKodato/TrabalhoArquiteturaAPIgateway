package com.puc.cursos.service;

import com.puc.cursos.dto.CursoRequest;
import com.puc.cursos.model.Curso;
import com.puc.cursos.repository.CursoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public Curso cadastrar(CursoRequest request) {
        if (cursoRepository.existsByCodigo(request.codigo())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Código de curso já cadastrado");
        }

        Curso curso = new Curso(request.nome(), request.codigo(), request.cargaHoraria());
        return cursoRepository.save(curso);
    }

    public List<Curso> listar() {
        return cursoRepository.findAll();
    }

    public Curso buscarPorId(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Curso não encontrado"));
    }
}
