package com.danti.football.repository;

import java.util.List;

import com.danti.football.model.Match;

public interface MatchRepository {
	List<Match> findAll();
	Match findById(String id);
	void save(Match match);
	void delete(String id);
}
