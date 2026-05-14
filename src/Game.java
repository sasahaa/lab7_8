import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class Game implements Runnable {
    private Socket socket;
    private char[][] board = {{' ', ' ', ' '}, {' ', ' ', ' '}, {' ', ' ', ' '}};

    public Game(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();
        try (DataInputStream in = new DataInputStream(socket.getInputStream());
             DataOutputStream out = new DataOutputStream(socket.getOutputStream())) {

            out.writeUTF("Підключено до потоку: " + threadName + " Ви граєте за 'X'");

            while (true) {
                int row = in.readInt();
                int col = in.readInt();

                if (isValidMove(row, col)) {
                    board[row][col] = 'X';

                    if (checkWin('X')) {
                        out.writeUTF("Перемога! Ви обіграли сервер.");
                        sendBoard(out);
                        break;
                    }

                    makeServerMove();

                    if (checkWin('O')) {
                        out.writeUTF("Сервер переміг!");
                        sendBoard(out);
                        break;
                    }

                    out.writeUTF("Хід прийнято.");
                    sendBoard(out);
                } else {
                    out.writeUTF("Помилка: клітинка зайнята.");
                    sendBoard(out);
                }
            }
        } catch (IOException e) {
            System.out.println("Клієнт у потоці " + threadName + " від'єднався.");
        } finally {
            try { socket.close(); } catch (IOException e) { e.printStackTrace(); }
        }
    }

    private boolean isValidMove(int row, int col) {
        return row >= 0 && row < 3 && col >= 0 && col < 3 && board[row][col] == ' ';
    }

    private void makeServerMove() {
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (board[i][j] == ' ') {
                    board[i][j] = 'O';
                    return;
                }
            }
        }
    }

    private void sendBoard(DataOutputStream out) throws IOException {
        StringBuilder stringBuilder1 = new StringBuilder("\n");
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                stringBuilder1.append("[").append(board[i][j]).append("]");
            }
            stringBuilder1.append("\n");
        }
        out.writeUTF(stringBuilder1.toString());
    }

    private boolean checkWin(char s) {
        for (int i = 0; i < 3; i++) {
            if (board[i][0] == s && board[i][1] == s && board[i][2] == s) return true;
            if (board[0][i] == s && board[1][i] == s && board[2][i] == s) return true;
        }
        return (board[0][0] == s && board[1][1] == s && board[2][2] == s) ||
                (board[0][2] == s && board[1][1] == s && board[2][0] == s);
    }
}
