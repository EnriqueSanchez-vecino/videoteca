package com.videoteca;

import java.io.File;
import java.sql.*;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

public class Main {

    static String url = "jdbc:postgresql://localhost:5432/videoteca";
    static String usuario = "postgres";
    static String password = "1234";

    public static void main(String[] args) {
        crearTabla();

        // 5 peliculas de prueba
        insertarPelicula("El Padrino", "Francis Ford Coppola", "Drama", 1972, 175, "Blu-ray", "Edición coleccionista", "Un patriarca mafioso cede su imperio a su hijo.");
        insertarPelicula("La lista de Schindler", "Steven Spielberg", "Drama histórico", 1993, 195, "DVD", "Nuevo", "Un empresario salva a cientos de judíos.");
        insertarPelicula("Pulp Fiction", "Quentin Tarantino", "Crimen", 1994, 154, "Blu-ray", "Usado", "Varias historias de criminales se cruzan.");
        insertarPelicula("El caballero oscuro", "Christopher Nolan", "Acción", 2008, 152, "4K", "Nuevo", "Batman se enfrenta al Joker.");
        insertarPelicula("Origen", "Christopher Nolan", "Ciencia ficción", 2010, 148, "Blu-ray", "Nuevo", "Un ladrón roba ideas entrando en los sueños.");

        // Metodo A: XML -> base de datos
        importarXML("peliculas.xml");

        // Metodo B: base de datos -> XML (si pasas un parametro, usa ese nombre)
        String salida = "exportado.xml";
        if (args.length > 0) {
            salida = args[0];
        }
        exportarXML(salida);
    }

    /** Crea la tabla peliculas si no existe. */
    public static void crearTabla() {
        String sql = "CREATE TABLE IF NOT EXISTS peliculas ("
                + "id SERIAL PRIMARY KEY, "
                + "titulo VARCHAR(200) NOT NULL, "
                + "director VARCHAR(100), "
                + "genero VARCHAR(50), "
                + "anio INTEGER, "
                + "duracion INTEGER, "
                + "sinopsis TEXT, "
                + "formato VARCHAR(50), "
                + "estado VARCHAR(30), "
                + "fecha_adquisicion DATE)";
        try (Connection con = DriverManager.getConnection(url, usuario, password);
             Statement st = con.createStatement()) {
            st.execute(sql);
            System.out.println("Tabla creada");
        } catch (SQLException e) {
            System.out.println("Error al crear la tabla: " + e.getMessage());
        }
    }

    /** Inserta una pelicula en la tabla. */
    public static void insertarPelicula(String titulo, String director, String genero,
                                        int anio, int duracion, String formato,
                                        String estado, String sinopsis) {
        String sql = "INSERT INTO peliculas (titulo, director, genero, anio, duracion, formato, estado, sinopsis, fecha_adquisicion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, CURRENT_DATE)";
        try (Connection con = DriverManager.getConnection(url, usuario, password);
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, titulo);
            ps.setString(2, director);
            ps.setString(3, genero);
            ps.setInt(4, anio);
            ps.setInt(5, duracion);
            ps.setString(6, formato);
            ps.setString(7, estado);
            ps.setString(8, sinopsis);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al insertar: " + e.getMessage());
        }
    }

    /**
     * Metodo A: lee el XML e inserta cada pelicula en la base de datos.
     * @param ruta ruta del archivo XML
     */
    public static void importarXML(String ruta) {
        int contador = 0;
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new File(ruta));
            NodeList peliculas = doc.getElementsByTagName("pelicula");

            for (int i = 0; i < peliculas.getLength(); i++) {
                Element p = (Element) peliculas.item(i);
                String titulo = p.getElementsByTagName("titulo").item(0).getTextContent();
                String director = p.getElementsByTagName("director").item(0).getTextContent();
                String genero = p.getElementsByTagName("genero").item(0).getTextContent();
                int anio = Integer.parseInt(p.getElementsByTagName("anio").item(0).getTextContent());
                int duracion = Integer.parseInt(p.getElementsByTagName("duracion").item(0).getTextContent());
                String formato = p.getElementsByTagName("formato").item(0).getTextContent();
                String estado = p.getElementsByTagName("estado").item(0).getTextContent();
                String sinopsis = p.getElementsByTagName("sinopsis").item(0).getTextContent();

                insertarPelicula(titulo, director, genero, anio, duracion, formato, estado, sinopsis);
                contador++;
            }
        } catch (Exception e) {
            System.out.println("Error al importar el XML: " + e.getMessage());
        }
        System.out.println("Peliculas insertadas desde el XML: " + contador);
    }

    /**
     * Metodo B: guarda todas las peliculas de la tabla en un archivo XML.
     * @param ruta ruta del archivo XML que se crea
     */
    public static void exportarXML(String ruta) {
        int contador = 0;
        try (Connection con = DriverManager.getConnection(url, usuario, password);
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM peliculas ORDER BY id")) {

            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element raiz = doc.createElement("peliculas");
            doc.appendChild(raiz);

            while (rs.next()) {
                Element pelicula = doc.createElement("pelicula");

                Element titulo = doc.createElement("titulo");
                titulo.setTextContent(rs.getString("titulo"));
                pelicula.appendChild(titulo);

                Element director = doc.createElement("director");
                director.setTextContent(rs.getString("director"));
                pelicula.appendChild(director);

                Element genero = doc.createElement("genero");
                genero.setTextContent(rs.getString("genero"));
                pelicula.appendChild(genero);

                Element anio = doc.createElement("anio");
                anio.setTextContent(rs.getString("anio"));
                pelicula.appendChild(anio);

                Element duracion = doc.createElement("duracion");
                duracion.setTextContent(rs.getString("duracion"));
                pelicula.appendChild(duracion);

                Element formato = doc.createElement("formato");
                formato.setTextContent(rs.getString("formato"));
                pelicula.appendChild(formato);

                Element estado = doc.createElement("estado");
                estado.setTextContent(rs.getString("estado"));
                pelicula.appendChild(estado);

                Element sinopsis = doc.createElement("sinopsis");
                sinopsis.setTextContent(rs.getString("sinopsis"));
                pelicula.appendChild(sinopsis);

                raiz.appendChild(pelicula);
                contador++;
            }

            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.transform(new DOMSource(doc), new StreamResult(new File(ruta)));

        } catch (Exception e) {
            System.out.println("Error al exportar el XML: " + e.getMessage());
        }
        System.out.println("Peliculas grabadas en el XML: " + contador);
    }
}