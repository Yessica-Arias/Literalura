package com.alura.literatura;

import com.alura.literatura.model.*;
import com.alura.literatura.repository.AutorRepository;
import com.alura.literatura.repository.LibroRepository;
import com.alura.literatura.service.ConsumoApi;
import com.alura.literatura.service.ConvierteDatos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

@SpringBootApplication
public class LiteraluraApplication implements CommandLineRunner {

    ConsumoApi consumoApi = new ConsumoApi();
    ConvierteDatos conversor = new ConvierteDatos();
    @Autowired
    private LibroRepository libroRepository;
    @Autowired
    private AutorRepository autorRepository;

	public static void main(String[] args) {
		SpringApplication.run(LiteraluraApplication.class, args);
	}

    @Override
    public void run(String... args) throws Exception {
        mostrarMenu();
    }

    public void mostrarMenu() {

        Scanner teclado = new Scanner(System.in);
        int opcion = -1;

        while (opcion != 0) {

            System.out.println("""
                    --------------------------------------
                    Elija la opción a través de su número
                    
                    1 - Buscar libro por título
                    2 - Listar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    0 - Salir
                    
                    """);

            opcion = teclado.nextInt();
            teclado.nextLine();

            switch (opcion) {

                case 1:
                    System.out.println("-------------------------");
                    System.out.println("Escribe el nombre del libro:");
                    var titulo = teclado.nextLine();

                    String url = "https://gutendex.com/books/?search=" + titulo.replace(" ", "+");

                    var json = consumoApi.obtenerDatos(url);

                    DatosRespuesta datos = conversor.obtenerDatos(json, DatosRespuesta.class);

                    Optional<DatosLibro> libroBuscado = datos.getResultados().stream().findFirst();

                    if (libroBuscado.isPresent()) {

                        DatosLibro datosLibro = libroBuscado.get();
                        DatosAutor datosAutor = datosLibro.autores().get(0);

                        Autor autor = new Autor(datosAutor.nombre(), datosAutor.nacimiento(), datosAutor.fallecimiento());
                        autorRepository.save(autor);

                        Libro libros = new Libro(datosLibro.titulo(), datosLibro.idiomas(), datosLibro.numeroDescargas(), autor);
                        libroRepository.save(libros);

                        System.out.println("Titulo: " + libros.getTitulo());
                        System.out.println("Idioma: " + libros.getIdioma());
                        System.out.println("Descargas: " + libros.getDescargas());

                        if (libros.getAutor() != null) {
                            System.out.println("Autor: " + libros.getAutor().getNombre());
                        } else {
                            System.out.println("Autor no disponible");
                        }

                    } else {
                        System.out.println("Libro no encontrado");
                    }
                    break;


                case 2:
                    List<Libro> libros = libroRepository.findAll();
                    for (Libro libro1: libros) {
                        System.out.println("Titulo: "+ libro1.getTitulo());
                        if (libro1.getAutor() != null) {
                            System.out.println("Autor: " + libro1.getAutor().getNombre());
                        }
                        System.out.println("Idioma: " + libro1.getIdioma());
                        System.out.println("Descargas: " + libro1.getDescargas());
                        System.out.println("-------------------------");
                    }

                    break;

                case 3:

                    List<Autor> autors = autorRepository.findAll();

                    autors.forEach(a-> System.out.println(
                            "Autor: " + a.getNombre() +
                                    " Fecha de Nacimiento: " + a.getNacimiento() +
                                    " Fecha de Fallecimiento: " + a.getFallecimiento()
                    ));
                    System.out.println("-----------------------------");

                    break;

                case 4:

                    System.out.println("Ingrese el año para consultar autores vivos: ");
                    int anio = 0;
                    try {
                        anio=Integer.parseInt(teclado.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Año invalido intenta de nuevo.");
                        break;
                    }

                    List<Autor> autoresVivos = autorRepository.findByNacimientoLessThanEqualAndFallecimientoGreaterThanEqual(anio,anio);

                    if (autoresVivos.isEmpty()) {
                        System.out.println("No se encontraron autores vivos en este año");
                    } else {
                        autoresVivos.forEach(a -> System.out.println("Autor: "+a.getNombre()+" "+a.getNacimiento()+" - "+a.getFallecimiento()));

                    }

                    break;

                case 5:

                    System.out.println("Elige el idiooma para buscar la cantidad de libros: ");
                    System.out.println("1. Español");
                    System.out.println("2. Ingles");
                    int opcionIdioma = teclado.nextInt();
                    teclado.nextLine();

                    String idiomaElegido = opcionIdioma == 1? "es":"en";
                    long cantidad = libroRepository.countByIdioma(idiomaElegido);

                    System.out.println("Cantidad de libros en " + (idiomaElegido.equals("es")? "Español":"Ingles")+":"+cantidad);

                    break;

                case 0:
                    System.out.println("Cerrando aplicación");
                    break;

                default:
                    System.out.println("Opción inválida");
            }

        }
    }
}
