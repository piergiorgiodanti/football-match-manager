package com.danti.football.controller;

import com.danti.football.model.Team;
import com.danti.football.repository.TeamRepository;
import com.danti.football.view.MatchManagerView;

public class TeamController {

	private final MatchManagerView managerView;
	private final TeamRepository teamRepository;

	public TeamController(MatchManagerView managerView, TeamRepository teamRepository) {
		this.managerView = managerView;
		this.teamRepository = teamRepository;
	}

	public void allTeams() {
		managerView.showAllTeams(teamRepository.findAll());
	}

	public void newTeam(Team team) {
		Team existingTeam = teamRepository.findById(team.getId());
		if(existingTeam != null) {
			managerView.showTeamError("Already existing team with id " + team.getId(), existingTeam);
			return;
		}
		
		teamRepository.save(team);
		managerView.teamAdded(team);
	}
}
