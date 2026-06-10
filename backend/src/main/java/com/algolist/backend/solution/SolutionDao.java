package com.algolist.backend.solution;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface SolutionDao {

	List<SolutionDto> selectSolutions(@Param("userId") Long userId, @Param("userProblemId") Long userProblemId);

	SolutionDto selectSolution(@Param("userId") Long userId, @Param("solutionId") Long solutionId);

	int countUserProblem(@Param("userId") Long userId, @Param("userProblemId") Long userProblemId);

	int insertSolution(SolutionDto solution);
}
