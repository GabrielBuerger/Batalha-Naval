import java.util.Random;
import java.util.Scanner;

public class App {
// ---------------------------------------------------------- 
    // Main loop
    public static void main (String[] args){
        Scanner input = new Scanner(System.in);
    // -----------------------------------------------------------
    // Definição de elementos

        // definir unidades
        //  Tamanhos de navios / quantidade de cada unidade
        int[] p = { // Porta-aviões
        4, // tamanho
        1};// unidades
        int[] c = { // Cruzadores
        3, // tamanho
        2};// unidades
        int[] d = { // Destroyers
        2, // tamanho
        3};// unidades
        int[] s = { // Submarinos
        1, // tamanho
        4};// unidades
        // Agrupar unidades
        int[][] unitList = {p,c,d,s}; //{{4, 1}, {3, 2}, {2, 3}, {1, 4}}
        int totalUnits = 0;
        for (int i=0; i<unitList.length; i++){
            totalUnits = totalUnits + unitList[i][1];
        }

        // Quantidade de ações/tiros do jogador
        int playerActions = 30; 

        // Definir mapa
        // Tamanho do mapa
        int m = 8;
        String[][] map = new String[m][m];

        boolean run = true;
        // Tela de menu inicial
        while (run){
            System.out.println("-----------------------");
            System.out.println("BATALHA NAVAL - O JOGO");
            System.out.println("-----------------------");
            System.out.println("1 - Iniciar jogo");
            System.out.println("2 - Ler tutorial");
            System.out.println("3 - Sair");
            System.out.print("C: ");
            int select = input.nextInt();
            switch (select) {
                // Carrega mapa e inicia a partida
                case 1:
                    loading(map, unitList);
                    play(map, playerActions, totalUnits);
                    break;
                case 2:
                // Tutorial
                    System.out.println("Sargento! trago-lhe aqui os relatórios que o senhor me pediu: para afundarmos as tropas inimigas, basta inserir as coordenadas do mapa, caso acertarmos, o visor indicará a letra A, caso contrário mostrará um X; Ao afundarmos todos os navios, nossa missão estará cumprida, mas só temos 30 disparos de misseis, teremos que ser bem estratégicos com nossos recursos... E este foi o relatório, obrigado, Senhor!");
                    break;
                case 3: 
                // Sair do jogo
                    run = false;
                    break;
                default:
                // Tratamento de erro
                    System.out.println("Escolha inválida");
                    break;
            }
        }
    }
// -----------------------------------------------------------
    // Gerar partida
    public static void loading(String[][] map, int[][] unitsList) {
    
        // Gerar navios dentro do mapa
        for (int unitModel=0; //percorrer cada modelo de navio
            unitModel<unitsList.length; 
            ){ 
            unitsList[unitModel][1]--; // decrementa unidades
            // Enquanto houver unidades desse modelo, gerar navios
            map = spawn(map, unitsList[unitModel]);
            if (unitsList[unitModel][1] == 0){ // Se as unidades de dado modelo acabarem...
                unitModel++; // Então pulamos para o próximo modelo
            }
        }
    }
// -----------------------------------------------------------  
    // Gerar unidades no mapa, sem sobrepôr
    public static String[][] spawn(String[][] map, int[] unit){
        boolean generating = true;
        Random rand = new Random();

        int unitSize = unit[0]; // Tamanho do navio em geração
        boolean position; // orientação do navio (true = vertical, false = horizontal)
        int x,y; // Coordenadas dos navios, variáveis inicializadas
        int mapSize = map.length; // tamanho do mapa
    // -----------------------------------------------------------
    // Definir posição do navio
        while (generating){
                     
            // Definir orientação do navio
            position = rand.nextBoolean();

            // Definir coordenadas iniciais
            // (com base no tamanho do próprio navio, evitando que ele ultrapasse as laterais)

            x = rand.nextInt(mapSize-unitSize+1); 
            y = rand.nextInt(mapSize-unitSize+1); 
            
    // -----------------------------------------------------------
        // Conferir sobreposição de navios
            for (int i=0; i<(unitSize);i++){
                
                if (position == false){ // Navio na horizontal
                    if (map[x+i][y] != null){
                        // Se sobrepôr um navio, gere outro valor
                        x = rand.nextInt(mapSize-unitSize+1);
                        y = rand.nextInt(mapSize-unitSize+1);
                        i = 0; // Recomeçar com outras coordenadas
                    }
                } else if (position == true){ // Navio na vertical
                    if (map[x][y+i] != null){
                        x = rand.nextInt(mapSize-unitSize+1);
                        y = rand.nextInt(mapSize-unitSize+1);
                        i = 0; // Recomeçar com outras coordenadas
                    }
                }
            }
    // -----------------------------------------------------------
        // Gerar navios
            for (int i = 0; i<(unitSize); i++) {
                if (position == false){ // Navio na horizontal
                    map[x+i][y] = " N";
                } else if (position == true){ // Navio na vertical
                    map[x][y+i] = " N";
                }
            }
            generating = false;   
        }
        return map;
    }
// -----------------------------------------------------------
    // rederizar mapa com unidades
    public static void render(String[][] map){
        int m = map.length;

        // Print do mapa
        System.out.println("   1  2  3  4  5  6  7  8");
        for (int x=0; x<m; x++){
            System.out.print((x+1) + " ");
            for (int y=0; y<m; y++){
                if (map[x][y] == null){
                    System.out.print(" ~ ");
                } else {
                    System.out.printf("%s ", map[x][y]);
                }
            }
            System.out.print("\n");
        }
        System.out.println("-----------------------");
    }
// -----------------------------------------------------------
    // Função da gameplay do jogador
    public static void play(String[][] mainMap, int shots, int units) {
        // Definir mapa que irá aparecer para o jogador, com os alvos escondidos
        String[][] playerMap = new String[8][8];
        Scanner input = new Scanner(System.in); 
        int x,y;
        boolean play = true;
        do { // Mostrar mapa do jogador 
            render(playerMap);
            System.out.printf("Disparos remanescentes: %d \n", shots);
            System.out.printf("Alvos remanescentes: %d \n", units);
            // Escolha do jogador aonde disparar
            System.out.print("Selecione a coordenada X: ");
            x = input.nextInt()-1;
            System.out.print("Selecione a coordenada Y: ");
            y = input.nextInt()-1;
            // Tratamento de erro para posições que excedam o limite do mapa, sem considerar como munição gasta
            if (y>=8||x>=8){
                System.out.println("Posição inexistente");
                continue;
            } // Se ouver navio, denote-o no mapa com a letra "A", retire navios remanescentes e 1 unidade de munições
            if (" N".equals(mainMap[x][y])){
                playerMap[x][y] = " A";
                shots--;
                units--;
            // Se no mapa do jogador já tiver sido disparado, apenas pule a ação sem desconsiderar nada
            } else if(" X".equals(mainMap[x][y]) || " A".equals(mainMap[x][y])) {
                continue;
            // Se acertar no mar, marque com um "X" no mapa e retire 1 munição
            } else {
                playerMap[x][y] = " X";
                shots--;
            }
            if (shots == 0){ // Se acabarem munições e ainda houverem tropas, então será derrota
                System.out.println("-----------------------");
                System.out.println("       GAME OVER       ");
                System.out.println("-----------------------");
                play=false; // Fim de jogo 
            } else if (units == 0){ // Se destruir todas as tropas, então será vitória
                System.out.println("-----------------------");
                System.out.println("       VICTORY!!       ");
                System.out.println("-----------------------");
                play=false; // Fim de jogo
            }
        } while (play);
    }
}
// -----------------------------------------------------------
