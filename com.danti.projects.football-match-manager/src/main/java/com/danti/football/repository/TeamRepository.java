package com.danti.football.repository;

import java.util.List;

import com.danti.football.model.Team;

public interface TeamRepository {
	List<Team> findAll();
	Team findById(String id);
	void save(Team team);
}
