package juego;

import java.io.*;
import java.util.*;
import java.util.Random;
import java.util.Scanner;

public class Ahorcado {

    private static final int MAX_FALLOS = 6;
    private static final String FICHERO_PALABRAS = "palabras.txt";

    // Palabras por defecto si no se encuentra el fichero
    private static final String[] PALABRAS_DEFECTO = {
            "programacion", "java", "ordenador", "teclado", "variable",
            "git", "algoritmo", "servidor", "compilador", "bucle"
    };

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Random random = new Random();
        boolean seguirJugando = true;

        System.out.println("=== JUEGO DEL AHORCADO ===");

        // Mejora 1: cargar palabras desde un fichero externo
        List<String> palabras = cargarPalabras(FICHERO_PALABRAS);
        if (palabras.isEmpty()) {
            palabras = Arrays.asList(PALABRAS_DEFECTO);
            System.out.println("No se encontró el fichero de palabras. Se usarán palabras por defecto.");
        }

        while (seguirJugando) {
            String palabra = palabras.get(random.nextInt(palabras.size()));
            jugarRonda(palabra, sc);

            System.out.print("¿Quieres jugar otra vez? (s/n): ");
            String respuesta = sc.nextLine().trim().toLowerCase();
            seguirJugando = respuesta.equals("s");
        }

        System.out.println("¡Hasta la próxima!");
        sc.close();
    }

    /**
     * Mejora 1: lee las palabras desde un fichero de texto, una palabra por línea.
     * Si el fichero no existe o hay un error, devuelve una lista vacía.
     */
    private static List<String> cargarPalabras(String nombreFichero) {
        List<String> lista = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(nombreFichero))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                linea = linea.trim().toLowerCase();
                if (!linea.isEmpty()) {
                    lista.add(linea);
                }
            }
        } catch (IOException e) {
            // Fichero no encontrado, se devuelve lista vacía y se usará el array por defecto
        }
        return lista;
    }

    private static void jugarRonda(String palabra, Scanner sc) {
        StringBuilder oculta = new StringBuilder("_".repeat(palabra.length()));
        StringBuilder letrasUsadas = new StringBuilder();
        int fallos = 0;
        int intentos = 0; // Mejora 2: contador total de intentos válidos

        while (fallos < MAX_FALLOS && oculta.indexOf("_") != -1) {
            System.out.println("\n" + dibujo(fallos));
            System.out.println("Palabra: " + oculta.toString().replace("", " ").trim());
            System.out.println("Letras usadas: " + letrasUsadas);
            // Mejora 2: mostrar intentos, fallos y restantes de forma clara
            System.out.println("Intentos: " + intentos + "   |   Fallos: " + fallos + "/" + MAX_FALLOS
                    + "   |   Restantes: " + (MAX_FALLOS - fallos));
            System.out.print("Introduce una letra: ");

            String entrada = sc.nextLine().trim().toLowerCase();

            if (entrada.length() != 1 || !Character.isLetter(entrada.charAt(0))) {
                System.out.println("Introduce una sola letra.");
                continue;
            }

            char letra = entrada.charAt(0);
            intentos++; // Mejora 2: cada intento válido se suma al contador

            if (letrasUsadas.indexOf(String.valueOf(letra)) != -1) {
                System.out.println("Ya has usado esa letra.");
                continue;
            }

            letrasUsadas.append(letra).append(" ");

            if (palabra.indexOf(letra) != -1) {
                for (int i = 0; i < palabra.length(); i++) {
                    if (palabra.charAt(i) == letra) {
                        oculta.setCharAt(i, letra);
                    }
                }
                System.out.println("¡Bien! La letra está en la palabra.");
            } else {
                fallos++;
                System.out.println("La letra no está. Fallos: " + fallos + "/" + MAX_FALLOS);
            }
        }

        System.out.println("\n" + dibujo(fallos));
        if (oculta.indexOf("_") == -1) {
            System.out.println("¡Enhorabuena! Has adivinado: " + palabra);
        } else {
            System.out.println("Has perdido. La palabra era: " + palabra);
        }
        // Mejora 2: resumen de la ronda
        System.out.println("Ronda terminada. Intentos totales: " + intentos + ", Fallos: " + fallos);
    }

    /**
     * Mejora 3: dibuja el muñeco del ahorcado en ASCII según el número de fallos.
     * Cada etapa muestra una parte más del cuerpo del muñeco ahorcado.
     */
    private static String dibujo(int fallos) {
        String[] dibujos = {
            "  +---+\n  |   |\n      |\n      |\n      |\n      |\n=========",
            "  +---+\n  |   |\n  O   |\n      |\n      |\n      |\n=========",
            "  +---+\n  |   |\n  O   |\n  |   |\n      |\n      |\n=========",
            "  +---+\n  |   |\n  O   |\n /|   |\n      |\n      |\n=========",
            "  +---+\n  |   |\n  O   |\n /|\\  |\n      |\n      |\n=========",
            "  +---+\n  |   |\n  O   |\n /|\\  |\n /    |\n      |\n=========",
            "  +---+\n  |   |\n  O   |\n /|\\  |\n / \\  |\n      |\n========="
        };
        if (fallos < 0) {
            fallos = 0;
        }
        if (fallos > MAX_FALLOS) {
            fallos = MAX_FALLOS;
        }
        return dibujos[fallos];
    }

}