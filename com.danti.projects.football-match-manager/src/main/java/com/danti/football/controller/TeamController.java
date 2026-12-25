package com.danti.football.controller;

import com.danti.football.repository.TeamRepository;
import com.danti.football.view.MatchManagerView;

public class TeamController {

	private MatchManagerView managerView;
	private TeamRepository teamRepository;

	public TeamController(MatchManagerView managerView, TeamRepository teamRepository) {
		this.managerView = managerView;
		this.teamRepository = teamRepository;
	}

	public void allTeams() {
		managerView.showAllTeams(teamRepository.findAll());
	}
}
