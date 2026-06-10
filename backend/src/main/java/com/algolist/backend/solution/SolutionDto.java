package com.algolist.backend.solution;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SolutionDto {
	private Long solutionId;
	private Long userProblemId;
	private String algorithm;
	private String type;
	private String language;
	private String code;
}
