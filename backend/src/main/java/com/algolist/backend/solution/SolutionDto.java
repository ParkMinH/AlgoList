package com.algolist.backend.solution;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
// Solution 컬럼 값들을 가지고 있는 Dto
public class SolutionDto {
	private Long solutionId;
	private Long userProblemId;
	private String algorithm;
	private String type;
	private String language;
	private String fileName;
	private String code;
}
