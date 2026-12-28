package com.danti.football.controller;

import com.danti.football.model.Match;
import com.danti.football.repository.MatchRepository;
import com.danti.football.repository.TeamRepository;
import com.danti.football.view.MatchManagerView;

public class MatchController {

	private final MatchManagerView managerView;
	private final TeamRepository teamRepository;
	private final MatchRepository matchRepository;

	public MatchController(MatchManagerView managerView, TeamRepository teamRepository,
			MatchRepository matchRepository) {
		this.managerView = managerView;
		this.teamRepository = teamRepository;
		this.matchRepository = matchRepository;
	}

	public void allMatches() {
		managerView.showAllMatches(matchRepository.findAll());
	}

	public void newMatch(Match match) {
		Match existingMatch = matchRepository.findById(match.getId());
		if (existingMatch != null) {
			managerView.showMatchError("Already existing match with id " + match.getId(),
					existingMatch);
			return;
		}
		if (match.getHomeScore() < 0 || match.getAwayScore() < 0) {
			managerView.showMatchError("Invalid score in match with id " + match.getId(), match);
			return;
		}
		if (match.getHomeTeamId().equals(match.getAwayTeamId())) {
			managerView.showMatchError("Home and away teams must be different", match);
			return;
		}
		if (teamRepository.findById(match.getHomeTeamId()) == null) {
			managerView.showMatchError("Home team does not exist", match);
			return;
		}
		if (teamRepository.findById(match.getAwayTeamId()) == null) {
			managerView.showMatchError("Away team does not exist", match);
			return;
		}
		matchRepository.save(match);
		managerView.matchAdded(match);
	}

	public void deleteMatch(Match matchToDelete) {
		if (matchRepository.findById(matchToDelete.getId()) == null) {
			managerView.showMatchError("No existing match with id " + matchToDelete.getId(),
					matchToDelete);
			return;
		}
		matchRepository.delete(matchToDelete.getId());
		managerView.matchRemoved(matchToDelete);
	}

}
