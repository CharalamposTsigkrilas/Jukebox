package jukebox;

import gr.hua.dit.oop2.musicplayer.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.logging.*;
import javax.swing.*;

public class Jukebox {

    // All static variables that we need in Jukebox clsss.

    // An index that shows the current position at the list of mp3 songs.
    static int index = 0;

    // 2 booleans that show the Repeat and Random button situation.
    static boolean randomToggled = false;
    static boolean repeatToggled = false;

    // Another boolean that tell us if the previous Status of Player was Paused.
    static boolean prevStatusPaused = false;

    // A Player's object.
    static Player p = PlayerFactory.getPlayer();

    // A logger that we use in Jukebox class.
    static final Logger logger = Logger.getLogger("Jukebox");

    /*
     * 2 static ArrayLists. One with that saves all mp3's paths as Files
     * and another that saves only the name of the songs as Strings.
     */
    static ArrayList<File> mp3SongsPath = new ArrayList<File>();
    static ArrayList<String> mp3Songs = new ArrayList<String>();

    public static void main(String[] args) {

        /*
         * At the end of the program we close the Player.
         * This can happen any time as soon as a window from graphical environmet
         * closes.
         */
        Runtime.getRuntime().addShutdownHook(new Thread(new Runnable() {
            @Override
            public void run() {
                p.close();
                System.out.println("\nProgram finished succesfuly!\n");
            }
        }, "Shutdown-thread"));

        // We set the level of the logger to INFO.
        logger.setLevel(Level.INFO);

        // We create a Random object.
        Random rand = new Random();

        // A File type variable that we assign a path every time.
        File path;

        // 2 more booleans that show if the input that user gives exists and has at
        // least one mp3 in it.
        boolean fileExists = false;
        boolean hasMP3s = false;

        // The while loop that checks those 2 things.
        while (fileExists == false || hasMP3s == false) {

            // Creating an object of ListCreate class
            ListCreate lc = new ListCreate();

            // Try-Catch must be used for IO Exceptions and NullPointerException in case of
            // the user closes the option panel.
            try {
                // Every time a panel that asks for input from user shows up.
                String input = JOptionPane.showInputDialog(null,
                        "Give the name of a folder/mp3/m3u, with the path (regular or absolute):", "Jukebox Player",
                        JOptionPane.PLAIN_MESSAGE);

                /*
                 * We assign the input (the path) into the 'path' variable.
                 * Then assignning the absolute path from the previous assignment into the same
                 * variable again.
                 */
                path = new File(input);
                path = new File(path.getCanonicalPath());

                // If file doesn't exists an error message shows up in a window.
                if (path.exists()) {
                    fileExists = true;
                } else {
                    fileExists = false;
                    JOptionPane.showMessageDialog(null, "The folder/mp3/m3u file doesn't exists!", "Jukebox Player",
                            JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                /*
                 * As soon as the input given is an mp3,m3u or a file, the correct method
                 * from ListCreate is called to create the 2 lists with mp3's (one with paths
                 * and one with names).
                 */
                if (input.endsWith(".mp3")) {
                    lc.listFromMp3(input, path);
                } else if (input.endsWith(".m3u")) {
                    lc.listFromM3u(input);
                } else if (path.isDirectory()) {
                    lc.listFromFolder(path);
                } else {
                    // Again here if wrong type is given another error message shows up.
                    JOptionPane.showMessageDialog(null, "Only folder/mp3/m3u file's name must be given!",
                            "Jukebox Player", JOptionPane.ERROR_MESSAGE);
                    continue;
                }

                // We get the 2 ArrayLists filled with songs or empty if no songs were in file
                // given.
                mp3SongsPath = lc.getMp3SongsPath();
                mp3Songs = lc.getMp3Songs();

                // If the file has no mp3's an error message shows up.
                if (!mp3SongsPath.isEmpty()) {
                    hasMP3s = true;
                } else {
                    JOptionPane.showMessageDialog(null, "No mp3 files was found inside the folder/m3u!",
                            "Jukebox Player", JOptionPane.ERROR_MESSAGE);
                }
            } catch (IOException e) {
                System.err.println("\nIO Exception: " + e.getMessage());
            } catch (NullPointerException e) {
                System.exit(0);
            }
        }

        // We create a String array that we copy all mp3's names in order to use it in a
        // JList.
        String[] songArray = new String[mp3Songs.size()];

        /*
         * Creating one more ArrayList that copies all the songs' paths.
         * Every time a song is been played, is been removed from this arraylist.
         * We need this for random strategy.
         */
        ArrayList<File> unplayedSongsPath = new ArrayList<File>();

        for (int i = 0; i < mp3Songs.size(); i++) {
            songArray[i] = mp3Songs.get(i);
            unplayedSongsPath.add(mp3SongsPath.get(i));
        }

        // Creating the frame that will conatains the JList, a JPanel with 2 JLabels,
        // and a JPanel with 6 buttons
        JFrame frame = new JFrame();

        // We adjust the frame(Title, size, visibility, Location and exit on close)
        frame.setTitle("Jukebox Player");
        frame.setSize(500, 280);
        frame.setVisible(true);
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // We creating the JList with all mp3's name.
        JList<String> songList = new JList<String>(songArray);

        // Adding a JScrollPane with the JList at the north of the frame.
        frame.add(new JScrollPane(songList), BorderLayout.NORTH);

        // Creating the button JPanel with 2 rows and 6 buttons.
        JPanel buttonJPanel = new JPanel();
        buttonJPanel.setLayout(new GridLayout(2, 6));

        // Creating all the buttons with a text.
        JButton pauseResume = new JButton("Resume");
        JToggleButton random = new JToggleButton("Random");
        JToggleButton repeat = new JToggleButton("On Repeat");
        JButton next = new JButton("Next");
        JButton stop = new JButton("Stop");
        JButton playFromTheBegginig = new JButton("Play");

        // Adding the buttons in the JPanel.
        buttonJPanel.add(random);
        buttonJPanel.add(repeat);
        buttonJPanel.add(stop);
        buttonJPanel.add(playFromTheBegginig);
        buttonJPanel.add(pauseResume);
        pauseResume.setVisible(false);
        buttonJPanel.add(next);

        // Adding the JPanel at the south of the frame.
        frame.add(buttonJPanel, BorderLayout.SOUTH);

        /*
         * 2 Labels. One that will show the name of the song and another that shows
         * the current situation of the Player and the time that the song is.
         */
        JLabel songLabel = new JLabel();
        JLabel statusLabel = new JLabel();

        // Adding the 2 labels in a new JPanel.
        JPanel infos = new JPanel();
        infos.add(songLabel, BorderLayout.NORTH);
        infos.add(statusLabel, BorderLayout.SOUTH);

        // Adding the JPanel with the 2 labels in the center of the frame.
        frame.add(infos, BorderLayout.CENTER);

        // Taking the staring situation of the Player that is IDLE.
        statusLabel.setText("-" + p.getStatus());

        /*
         * A mouse listener for the JList.
         * Every time a song is been clicked, the index takes the value
         * of the position that song is and the song starts to play immediately
         */
        songList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                JList songList = (JList) e.getSource();
                index = songList.locationToIndex(e.getPoint());
                System.out.println("\nSong cliked:  " + songArray[index]);

                // playFromTheBegginig button is auto clicked here.
                playFromTheBegginig.doClick();
            }
        });

        // An action listener for the pauseResume button. This part of code is working
        // every time the button is been clicked.
        pauseResume.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                System.out.println("\nButton 'Pause'/'Resume' was pressed");
                /*
                 * When the buuton is been clicked we change the text from "Resume" to "Pause"
                 * and opposite.
                 * also we make visible/unvisible the playFromTheBegginig button.
                 */
                if (pauseResume.getText().equals("Resume")) {
                    pauseResume.setText("Pause");
                    playFromTheBegginig.setVisible(false);

                    p.resume();
                } else if (pauseResume.getText().equals("Pause")) {
                    pauseResume.setText("Resume");
                    playFromTheBegginig.setVisible(true);

                    p.pause();
                }
            }
        });

        // An action listener for the random button. This part of code is working every
        // time the button is been clicked.
        random.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                System.out.println("\nButton 'Random' was pressed");
                if (random.isSelected()) {
                    randomToggled = true;
                } else {
                    randomToggled = false;
                }
            }
        });

        // An action listener for the repeat button. This part of code is working every
        // time the button is been clicked.
        repeat.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                System.out.println("\nButton 'Repeat' was pressed");
                if (repeat.isSelected()) {
                    repeatToggled = true;
                } else {
                    repeatToggled = false;
                }
            }
        });

        // An action listener for the next button. This part of code is working every
        // time the button is been clicked.
        next.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                System.out.println("\nButton 'Next' was pressed");

                /*
                 * Here we change the index with the current strategy.
                 * When repeat button is toggled, the index doesn't change.
                 */
                if (repeatToggled == false) {

                    if (randomToggled == false) {
                        index++;

                        /*
                         * When the index goes after the end of the list, index becomes zero
                         * and Player starts to play from the begginnig of the list.
                         */
                        if (index >= mp3SongsPath.size()) {
                            index = 0;
                        }

                    } else {

                        /*
                         * If all songs have been played no matter the order, Player wont't play random
                         * any more.
                         * all the songs will continue to be played in order, even if the random button
                         * is been clicked.
                         */
                        if (unplayedSongsPath.isEmpty()) {
                            System.out.println(
                                    "\nCan't play more songs with random order because all songs have been played at least once!");
                            System.out.println("Songs continue to be played in order.");

                            // random and then next button are auto clicked here.
                            random.doClick();
                            next.doClick();
                        } else {
                            int r = rand.nextInt(unplayedSongsPath.size());
                            index = mp3SongsPath.indexOf(unplayedSongsPath.get(r));
                        }

                    }

                }
                // playFromTheBegginig button is auto clicked here.
                playFromTheBegginig.doClick();
            }
        });

        // An action listener for the stop button. This part of code is working every
        // time the button is been clicked.
        stop.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                System.out.println("\nButton 'Stop' was pressed");

                p.stop();

                // When stop is been clicked pauseResume becomes unvisible and
                // playFromTheBegginig visible.
                pauseResume.setVisible(false);
                playFromTheBegginig.setVisible(true);
            }
        });

        // An action listener for the playFromTheBegginig button. This part of code is
        // working every time the button is been clicked.
        playFromTheBegginig.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent ae) {
                System.out.println("\nButton 'Play' was pressed");
                /*
                 * When playFromTheBegginig is been clicked playFromTheBegginig becomes
                 * unvisible,
                 * pauseResume visible and pauseResume text "Pause".
                 */
                playFromTheBegginig.setVisible(false);
                pauseResume.setVisible(true);
                pauseResume.setText("Pause");

                p.stop();

                // Song label text is been set to the name of the current song.
                songLabel.setText(mp3Songs.get(index));

                System.out.println("\nNow is playing:  " + mp3Songs.get(index));
                try {
                    InputStream song = new FileInputStream(mp3SongsPath.get(index));
                    p.startPlaying(song);
                } catch (FileNotFoundException e) {
                    System.err.println("\nFile " + mp3SongsPath.get(index) + " not found");
                } catch (PlayerException e) {
                    System.err.println("\nSomething's wrong with the player: " + e.getMessage());
                }

                // Every song that starts to play, is been removed from the unplayedSongsPath
                // ArrayList.
                if (!unplayedSongsPath.isEmpty()) {
                    unplayedSongsPath.remove(mp3SongsPath.get(index));
                }
            }
        });

        // A PlayerListener that shows the status every time the Player canges
        // situation.
        p.addPlayerListener(new PlayerListener() {
            @Override
            public void statusUpdated(PlayerEvent e) {
                System.out.println();
                logger.info("Status changed to " + e.getStatus() + "\n");

                // status Label text changes to the current status.
                statusLabel.setText("-" + e.getStatus());

                // When the current status is IDLE and previous was not PAUSED, next button is
                // auto clicked.
                if (e.getStatus() == Player.Status.IDLE && prevStatusPaused == false) {
                    next.doClick();
                }

                if (e.getStatus() == Player.Status.PAUSED) {
                    prevStatusPaused = true;
                } else {
                    prevStatusPaused = false;
                }
            }
        });

        // A ProgressListener that shows the time of the song that has passed.
        p.addProgressListener(new ProgressListener() {
            @Override
            public void progress(ProgressEvent e) {
                long seconds = e.getMicroseconds() / 1000000;
                long minitues, hours;

                minitues = TimeUnit.SECONDS.toMinutes(seconds);
                hours = TimeUnit.MINUTES.toHours(minitues);

                seconds %= 60;
                minitues %= 60;

                // Splitting the words by spaces from the status Label text to take the first
                // word that is the status.
                String[] labelTextSpaceSplited = (statusLabel.getText()).split("\\s");

                // Then we set text with the status and the time.
                String time = String.format("%02d:%02d:%02d", hours, minitues, seconds);
                statusLabel.setText(labelTextSpaceSplited[0] + "  " + time);
            }
        });
    }
}