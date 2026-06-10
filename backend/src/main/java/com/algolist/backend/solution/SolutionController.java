package com.algolist.backend.solution;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.algolist.backend.auth.CustomUserDetails;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/solutions")
@RequiredArgsConstructor
public class SolutionController {

	private final SolutionService solutionService;

	@GetMapping("/{userProblemId}")
	public ResponseEntity<?> selectSolutions(@AuthenticationPrincipal CustomUserDetails userDetails,
			@PathVariable Long userProblemId) {
		Long userId = userDetails.getUser().getUserId();
		List<SolutionDto> solutions = solutionService.selectSolutions(userId, userProblemId);

		return (solutions != null) ? ResponseEntity.status(HttpStatus.OK).body(solutions)
				: ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	}

	@PostMapping
	public ResponseEntity<?> insertSolution(@AuthenticationPrincipal CustomUserDetails userDetails,
			@RequestBody SolutionDto solution) {
		Long userId = userDetails.getUser().getUserId();
		SolutionDto saved = solutionService.insertSolution(userId, solution);

		return (saved != null) ? ResponseEntity.status(HttpStatus.CREATED).body(saved)
				: ResponseEntity.status(HttpStatus.NOT_FOUND).build();
	}
}
