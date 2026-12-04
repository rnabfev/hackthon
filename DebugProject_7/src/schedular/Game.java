package schedular;

public class Game {
	private String gameName;
	private int noOfPlayers;
	
	Game(){
	}
	
                
	public Game(String gameName, int noOfPlayers) {
		this.gameName = gameName;
		this.noOfPlayers = noOfPlayers;
	}

	public String getGameName() {
		return gameName;
	}
	
	public void setGameName(String gameName) {
		this.gameName = gameName;
	}
	
	public int getNoOfPlayers() {
		return noOfPlayers;
	}

	public void setNoOfPlayers(int noOfPlayers) {
		this.noOfPlayers = noOfPlayers;
	}
	
	
	@Override
	public int hashCode() {
		return gameName == null ? 0 : gameName.hashCode();
	}

	@Override
	public boolean equals(Object o) {
		if (this == o) {
			return true;
		}
		if (!(o instanceof Game)) {
			return false;
		}
		Game g = (Game) o;
		return gameName == null ? g.gameName == null : gameName.equals(g.gameName);
	}
	
	public String toString(){
		return this.gameName;
	}
}
