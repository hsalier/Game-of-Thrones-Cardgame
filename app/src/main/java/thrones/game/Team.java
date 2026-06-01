package thrones.game;

public class Team {
    private final int[] playerIndices;
    private int score;
    private final Pile teamPile;

    //team constructor
    public Team(int player1, int player2, Pile pile){
        this.playerIndices = new int[]{player1, player2};
        this.teamPile = pile;
        this.score = 0;
    }

    //add score calculated from ScoreCalc to team points
    public void addScore(int points){
        score += points;
    }
    //check if player is in said team
    public boolean containsPlayer(int playerIndex){
        return (playerIndices[0] == playerIndex) || (playerIndices[1] == playerIndex);
    }

    //teamPile getter
    public Pile getTeamPile(){
        return teamPile;
    }

    //score getter
    public int getScore(){
        return score;
    }

    //player in team getter
    public int[] getPlayerIndices(){
        return playerIndices;
    }
}
