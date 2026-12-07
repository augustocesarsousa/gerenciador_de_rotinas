package com.acsousa.gerenciador_de_rotinas.domain.project.usecases;

import com.acsousa.gerenciador_de_rotinas.common.exceptions.BusinessValidationException;
import com.acsousa.gerenciador_de_rotinas.common.exceptions.ResourceNotFoundException;
import com.acsousa.gerenciador_de_rotinas.domain.financialentry.repositories.FinancialEntryRepository;
import com.acsousa.gerenciador_de_rotinas.domain.project.models.ProjectModel;
import com.acsousa.gerenciador_de_rotinas.domain.project.repositories.ProjectRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeleteProjectUseCase {
    private final ProjectRepository projectRepository;
    private final FinancialEntryRepository financialEntryRepository;

    @Transactional
    public void execute(Long id) {
        log.info("Iniciando exclusão do projeto ID: {}", id);

        ProjectModel entity = projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto ou convênio não encontrado com o ID: " + id));

        if (financialEntryRepository.existsByProjectId(id)) {
            throw new BusinessValidationException("Não é possível excluir o projeto pois existem lançamentos financeiros vinculados a ele.");
        }

        projectRepository.delete(entity);
        log.info("Projeto ID {} excluído com sucesso.", id);
    }
}
