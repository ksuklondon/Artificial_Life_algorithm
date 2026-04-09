/* Sztuczne życie v.2.1

*/

import java.util.ArrayList;

class Init {
    static final int SIZE_WORLD = 10; //rozmiar świata - NIE ZMIENIAĆ
    static final int NUM_TACT = 150; //całkowita liczba taktów
    static final int VEW_NUM_TACT = 10; //co ile taktów wyświetla wyniki
    static final int START_NUM_CREEPERS = 700; //początkowa liczba pełzaczy
    static final int START_NUM_BACT = 500; //początkowa liczba bakterii
    static final int CREEPER_ENERGY_PRO_LIFE = 1;  //ilość energii potrzebna do urodzenia nowego pełzacza
    static final int CREEPER_INITIAL_ENERGY = 2; //zapas eneergii nowo urodzonego pełzacza
    static final int CREEPER_ENERGY_RESERVE = 2; //rezerwa energii zostawiana podczas rodzenia nowego pełzacza
    //potrzebna do przetrwania, gdy jest mało pożywienia
    static final int MAX_CREEPER_NUM_BORN_PER_TACK = 5; //maksymalna liczba pełzaczy rodzonych przez jednego
    //pełzacza w jednym takcie.
    // Liczba pełzaczy, które mogą się urodzić w jednym takcie jest ograniczona przez ilość energii pełzacza po
    // odjęciu CREEPER_ENERGY_RESERVE. Pełzacz nie może zgromadzić zbyt dużo energii, ponieważ gdy tylko
    // przekracza poziom energii równy CREEPER_ENERGY_PRO_LIFE + CREEPER_ENERGY_RESERVE w następnym takcie
    // rodzi co najmniej jednego pełzacza i jego poziom energii jest zmniejszana o CREEPER_ENERGY_PRO_LIFE
    // na każdego urodzonego pełzacza.

    static final int MAX_BACT_EATEN_BY_CREEPER = 16; //Maksymalna liczba bakterii zjadanych przez pełzacza
    //w jednym takcie
    static final double BACT_MULTIPLICATION_RATE = 0.5; //współczynnik rozmnażania bakterii - tyle nowych bakterii
    //powstaje z jednej backterii w każdym takcie.
    //MOŻE PRZYJMOWAĆ WARTOŚCI UŁAMKOWE.
    static final double BACT_SPREAD_RATE = 0.5; //współczynnik rozprzestrzeniania nowo urodzonych bakterii.
    //DOPUSZCZALNY ZAKRES: od 0 do 1
    //Np. przy wsp. = 0.7, 70% zostaje w komórce,
    //w której się urodziła, a 30% przenosi się
    //do sąsiednich losowo wybranych
    static final int BACT_NUM_LIMIT = 1000000; //graniczna liczba bakterii dla całego świata.
    //Po przekroczeniu tej liczby komórki umierają/koniec symulacji.

    //lista modyfikatorów pozycji - w niej określamy, które miejsca (względem obecnego położenia)
    //mają być sprawdzane/uwzględniane przy przemieszczaniu się pełzaczy lub bakterii z obecnego położenia
    static ArrayList<LocationModifier> initializedLocationModifiersList() {
        ArrayList<LocationModifier> locationModifiers = new ArrayList<>(4);
        locationModifiers.add(new LocationModifier(-1, 0));
        locationModifiers.add(new LocationModifier(1, 0));
        locationModifiers.add(new LocationModifier(0, -1));
        locationModifiers.add(new LocationModifier(0, 1));

        //możliwość sprawdzania dodatkowo komórek w narożnikach
//        locationModifiers.add(new LocationModifier(-1, -1));
//        locationModifiers.add(new LocationModifier(1, 1));
//        locationModifiers.add(new LocationModifier(-1, 1));
//        locationModifiers.add(new LocationModifier(1, -1));
        return locationModifiers;
    }

    // ============================================================
    // ETAP 2 – CHOROBA I LECZENIE
    // ============================================================

    // --- ZAKAŻENIE ---
    static final boolean DISEASE_ENABLED = true;
    static final String DISEASE_TYPE = "CONSTANT";
    // dostępne typy: "SINGLE" | "CONSTANT" | "DECREASING"

    static final int DISEASE_START_TACK = 50;
    static final int DISEASE_BACT_SINGLE = 800;      // dla SINGLE: jednorazowa dawka bakterii
    static final int DISEASE_BACT_PER_TACK = 250;    // dla CONSTANT i DECREASING: dawka na takt
    static final int DISEASE_DURATION = 10;           // dla CONSTANT i DECREASING: czas trwania zakażenia

    // --- LECZENIE ---
    static final boolean TREATMENT_ENABLED = true;
    static final String TREATMENT_TYPE = "SINGLE";
    // dostępne typy: "SINGLE" | "RECTANGULAR" | "DECREASING"

    static final int TREATMENT_START_TACK = 65;
    static final int TREATMENT_CREEPERS_SINGLE = 600;     // dla SINGLE: jednorazowa dawka pełzaczy
    static final int TREATMENT_CREEPERS_PER_TACK = 240;   // dla RECTANGULAR i DECREASING: dawka na takt
    static final int TREATMENT_DURATION = 5;              // dla RECTANGULAR i DECREASING: czas trwania leczenia
}

class LocationModifier {
    int modifyX, modifyY;

    LocationModifier(int x, int y) {
        modifyX = x;
        modifyY = y;
    }
}

public class ArtLife_2_1 {
    private static ArrayList<Integer> totallyCreepers = new ArrayList<>();
    private static ArrayList<Integer> totallyBacteria = new ArrayList<>();
    //powyżej kolekcje pomocnicze do zapamiętania liczby bakterii
    //i pełzaczy w każdym takcie, celem późniejszego wyświetlenia

    private static void bacteriaTest(World w) {
        //wyświetla konsolowo liczbę bakterii w danym takcie
        //w układzie tablicy
        for (int i = 0; i < Init.SIZE_WORLD; i++) {
            for (int j = 0; j < Init.SIZE_WORLD; j++)
                System.out.format("%4d", w.board[i][j].getBactNum());
            System.out.print("\n");
        }
    }

    private static void creepersTest(World w) {
        //wyświetla konsolowo liczbę pełzaczy w danym takcie
        //w układzie tablicy
        for (int i = 0; i < Init.SIZE_WORLD; i++) {
            for (int j = 0; j < Init.SIZE_WORLD; j++)
                System.out.format("%4d", w.board[i][j].getCreepersNum());
            System.out.print("\n");
        }
    }

    private static void mainTest(World w) {
        //wyświetla konsolowo w układzie tablicy
        //liczbę bakterii i pełzaczy w danym takcie
        for (int i = 0; i < Init.SIZE_WORLD; i++) {
            for (int j = 0; j < Init.SIZE_WORLD; j++)
                System.out.format("%8d|%-8d", w.board[i][j].getBactNum(),
                        w.board[i][j].getCreepersNum());
            System.out.println();
        }
    }

    private static int totalNum(World w, String what) {
        //zwraca sumaryczną liczbę bakterii, lub pełzaczy, w całym świecie
        int sum = 0;
        for (int i = 0; i < Init.SIZE_WORLD; i++)
            for (int j = 0; j < Init.SIZE_WORLD; j++)
                switch (what) {
                    case "BACTERIA":
                        sum += w.board[i][j].getBactNum();
                        break;
                    case "CREEPERS":
                        sum += w.board[i][j].getCreepersNum();
                }
        return sum;
    }

    private static void addNewBornOrganismsToMainWorldCellules(World mainWorld, World tempWorld) {
        for (int i = 0; i < Init.SIZE_WORLD; i++) {
            for (int j = 0; j < Init.SIZE_WORLD; j++) {
                mainWorld.board[i][j].addBactNum(tempWorld.board[i][j].getBactNum());
                mainWorld.board[i][j].creepers.addAll(tempWorld.board[i][j].creepers);
            }
        }
    }

    // ============================================================
    // ETAP 2 – metoda obsługująca zakażenie i leczenie w danym takcie
    // ============================================================
    private static void applyIntervention(World mainWorld, int numTact) {

        if (Init.DISEASE_ENABLED) {
            switch (Init.DISEASE_TYPE) {
                case "SINGLE":
                    if (numTact == Init.DISEASE_START_TACK) {
                        mainWorld.sowBacteries(Init.DISEASE_BACT_SINGLE);
                        System.out.println(">>> TAKT " + numTact
                                + ": ZAKAŻENIE jednorazowe – dodano "
                                + Init.DISEASE_BACT_SINGLE + " bakterii!");
                    }
                    break;

                case "CONSTANT":
                    if (numTact >= Init.DISEASE_START_TACK
                            && numTact < Init.DISEASE_START_TACK + Init.DISEASE_DURATION) {
                        mainWorld.sowBacteries(Init.DISEASE_BACT_PER_TACK);
                        System.out.println(">>> TAKT " + numTact
                                + ": ZAKAŻENIE stałe – dodano "
                                + Init.DISEASE_BACT_PER_TACK + " bakterii!");
                    }
                    break;

                case "DECREASING":
                    if (numTact >= Init.DISEASE_START_TACK
                            && numTact < Init.DISEASE_START_TACK + Init.DISEASE_DURATION) {
                        int elapsed = numTact - Init.DISEASE_START_TACK;
                        int dose;
                        if (Init.DISEASE_DURATION == 1) {
                            dose = Init.DISEASE_BACT_PER_TACK;
                        } else {
                            dose = (int) Math.round(
                                    Init.DISEASE_BACT_PER_TACK
                                            * (1.0 - (double) elapsed / (Init.DISEASE_DURATION - 1))
                            );
                        }
                        if (dose > 0) {
                            mainWorld.sowBacteries(dose);
                            System.out.println(">>> TAKT " + numTact
                                    + ": ZAKAŻENIE malejące – dodano " + dose
                                    + " bakterii (dawka " + (elapsed + 1)
                                    + "/" + Init.DISEASE_DURATION + ")");
                        }
                    }
                    break;

                default:
                    System.out.println(">>> Nieznany typ zakażenia: " + Init.DISEASE_TYPE);
            }
        }

        if (!Init.TREATMENT_ENABLED) return;

        switch (Init.TREATMENT_TYPE) {
            case "SINGLE":
                if (numTact == Init.TREATMENT_START_TACK) {
                    mainWorld.sowCreepers(Init.TREATMENT_CREEPERS_SINGLE);
                    System.out.println(">>> TAKT " + numTact
                            + ": LECZENIE jednorazowe – dodano "
                            + Init.TREATMENT_CREEPERS_SINGLE + " pełzaczy!");
                }
                break;

            case "RECTANGULAR":
                if (numTact >= Init.TREATMENT_START_TACK
                        && numTact < Init.TREATMENT_START_TACK + Init.TREATMENT_DURATION) {
                    mainWorld.sowCreepers(Init.TREATMENT_CREEPERS_PER_TACK);
                    System.out.println(">>> TAKT " + numTact
                            + ": LECZENIE prostokątne – dodano "
                            + Init.TREATMENT_CREEPERS_PER_TACK + " pełzaczy (dawka "
                            + (numTact - Init.TREATMENT_START_TACK + 1)
                            + "/" + Init.TREATMENT_DURATION + ")");
                }
                break;

            case "DECREASING":
                if (numTact >= Init.TREATMENT_START_TACK
                        && numTact < Init.TREATMENT_START_TACK + Init.TREATMENT_DURATION) {
                    int elapsed = numTact - Init.TREATMENT_START_TACK;
                    int dose;
                    if (Init.TREATMENT_DURATION == 1) {
                        dose = Init.TREATMENT_CREEPERS_PER_TACK;
                    } else {
                        dose = (int) Math.round(
                                Init.TREATMENT_CREEPERS_PER_TACK
                                        * (1.0 - (double) elapsed / (Init.TREATMENT_DURATION - 1))
                        );
                    }
                    if (dose > 0) {
                        mainWorld.sowCreepers(dose);
                        System.out.println(">>> TAKT " + numTact
                                + ": LECZENIE malejące – dodano " + dose
                                + " pełzaczy (dawka " + (elapsed + 1)
                                + "/" + Init.TREATMENT_DURATION + ")");
                    }
                }
                break;

            default:
                System.out.println(">>> Nieznany typ leczenia: " + Init.TREATMENT_TYPE);
        }
    }

    public static void main(String[] args) {
        World mainWorld = new World();
        World tempWorld; // dodatkowy świat potrzebny czasowo w trakcie creepersAndBacteriaAction
        // do przechowywania nowo urodzonych bakterii (wszystkich) i pełzaczy (tylko tych
        // które przemieszczają się do sąsiednich komórek), aby nie zwiększały populacji
        // w niewylosowanych jeszcze komórkach.
        // Po zakończaniu akcji pełzaczy i bakterii dla wszystkich komórek,
        // bakterie i pełzacze z tempWorld są dodawane do odpowiednich komórek mainWorld.
        // Przed każdym creepersAndBacteriaAction wykonywanym dla wszystkich komórek mainWorld,
        // tworzony jest nowy, pusty tempWorld.

        //--------------------------------------------------------
        //kod do testowania - nie używany w standardowej symulacji
        //--------------------------------------------------------
//        for (int i = 0; i < Init.SIZE_WORLD; i++) {
//            for (int j=0; j < Init.SIZE_WORLD; j++) {
//                mainWorld.setBacteriaNumAtPosition(5, i, j);
//            }
//        }
//        mainWorld.setOneCreeperAtPosition(5, 5);
        //--------------------------------------------------------
        //kod do testowania - nie używany w standardowej symulacji
        //--------------------------------------------------------

        mainWorld.sowBacteries(Init.START_NUM_BACT);
        mainWorld.sowCreepers(Init.START_NUM_CREEPERS);
        int numTact = 0, num, totalBactNum;

        System.out.println("Stan początkowy");
        mainTest(mainWorld);

        totallyCreepers.add(totalNum(mainWorld, "CREEPERS"));
        totallyBacteria.add(totalNum(mainWorld, "BACTERIA"));

        boolean prematureEndOfSimulation = false;
        while (numTact < Init.NUM_TACT && !prematureEndOfSimulation) {
            num = 0;
            while (num < Init.VEW_NUM_TACT && !prematureEndOfSimulation) {

                applyIntervention(mainWorld, numTact); // ETAP 2 – zakażenie i leczenie

                tempWorld = new World();
                mainWorld.creepersAndBacteriaAction (mainWorld, tempWorld);
                addNewBornOrganismsToMainWorldCellules (mainWorld, tempWorld);
                totallyCreepers.add(totalNum(mainWorld, "CREEPERS"));
                totalBactNum = totalNum(mainWorld, "BACTERIA");
                totallyBacteria.add(totalBactNum);

                if (totalBactNum > Init.BACT_NUM_LIMIT) prematureEndOfSimulation = true;

                num++;
                numTact++;
            }
            System.out.println("Przebieg " + numTact);
            mainTest(mainWorld);
        }

        System.out.println();
        System.out.println("---------------------------------------");
        System.out.println("Bacteries");
        for (int i = 0; i < totallyCreepers.size(); i++) {
            System.out.format("%8d%n", totallyBacteria.get(i));
            //System.out.println(i + "  " + totallyCreepers.get(i) + "  " + totallyBacteria.get(i));
        }
        System.out.println("Creepers");
        for (int i = 0; i < totallyCreepers.size(); i++) {
            System.out.format("%8d%n", totallyCreepers.get(i));
            //System.out.println(i + "  " + totallyCreepers.get(i) + "  " + totallyBacteria.get(i));
        }
        if (prematureEndOfSimulation) System.out.println("Sumaryczna liczba bakterii przekroczyła "+ Init.BACT_NUM_LIMIT
                + " - komórki umierają/koniec symulacji.");
        System.out.println();
    }
}