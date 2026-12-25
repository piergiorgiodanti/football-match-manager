package com.danti.football.view;

import java.util.List;

import com.danti.football.model.Match;
import com.danti.football.model.Team;

public interface MatchManagerView {
	void showAllTeams(List<Team> teams);
	void teamAdded(Team team);
	void showTeamError(String messsage, Team team);
	void showAllMatches(List<Match> matches);
	void matchAdded(Match match);
	void matchRemoved(Match match);
	void showMatchError(String message, Match match);
}
