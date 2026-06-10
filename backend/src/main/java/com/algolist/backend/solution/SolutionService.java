package com.algolist.backend.solution;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SolutionService {

	private final SolutionDao solutionDao;

	public List<SolutionDto> selectSolutions(Long userId, Long userProblemId) {
		if (!existsUserProblem(userId, userProblemId)) {
			return null;
		}

		return solutionDao.selectSolutions(userId, userProblemId);
	}

	public SolutionDto insertSolution(Long userId, SolutionDto solution) {
		validateSolution(solution);

		if (!existsUserProblem(userId, solution.getUserProblemId())) {
			return null;
		}

		int result = solutionDao.insertSolution(solution);

		if (result != 1) {
			return null;
		}

		return solutionDao.selectSolution(userId, solution.getSolutionId());
	}

	private boolean existsUserProblem(Long userId, Long userProblemId) {
		return userId != null && userProblemId != null && solutionDao.countUserProblem(userId, userProblemId) == 1;
	}

	private void validateSolution(SolutionDto solution) {
		if (solution == null
				|| solution.getUserProblemId() == null
				|| !StringUtils.hasText(solution.getAlgorithm())
				|| !StringUtils.hasText(solution.getType())
				|| !StringUtils.hasText(solution.getLanguage())
				|| !StringUtils.hasText(solution.getCode())) {
			throw new IllegalArgumentException("풀이 정보를 모두 입력해주세요.");
		}

		solution.setAlgorithm(solution.getAlgorithm().trim());
		solution.setType(solution.getType().trim());
		solution.setLanguage(solution.getLanguage().trim());
	}
}
