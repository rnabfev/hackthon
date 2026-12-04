package schedular;
import java.util.*;

public class Player implements Comparable<Player> {
	private String playerName;
	private ArrayList<Game> games = new ArrayList<Game>();

	public Player(String playerName) {
		super();
		this.playerName = playerName;
	}

	public Player(String playerName, ArrayList<Game> games) {
		super();
		this.playerName = playerName;
		if (games != null) {
			this.games = games;
		}
	}

	public String getPlayerName() {
		return playerName;
	}

	public void setPlayerName(String playerName) {
		this.playerName = playerName;
	}

	public ArrayList<Game> getGames() {
		return games;
	}

	public void setGames(ArrayList<Game> games) {
		this.games = games;
	}

	public String toString(){
		return playerName;
	}

	
	
	@Override
	public int hashCode() {
		return playerName == null ? 0 : playerName.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Player)) {
			return false;
		}
		Player p = (Player) o;
		return playerName == null ? p.playerName == null : playerName.equals(p.playerName);
	}

	@Override
	public int compareTo(Player p) {
		if (playerName == null && p.getPlayerName() == null) {
			return 0;
		}
		if (playerName == null) {
			return -1;
		}
		if (p.getPlayerName() == null) {
			return 1;
		}
		return playerName.compareTo(p.getPlayerName());
	}

	
}
