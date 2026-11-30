package es.ciudadescolar;

import java.io.File;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
        
        DboManager dbManager = new DboManager(new File("alumnos.db4o"), true);
        Direccion direccionAlumno1 = new Direccion("Calle Miguel Hernandez", 2, 28102);
        Alumno alumno1 = new Alumno(101, "Paco Sanz", "IES Ciudad Escolar", direccionAlumno1);
       
        if(dbManager.guardarAlumno(alumno1)){
            LOG.info("Guardado alumno ["+alumno1+"]");
        }

        Alumno alumnoAModificar = new Alumno(101, null, null, null);
        String nuevoNombre = "Mario Perez";
        if(dbManager.modificarNombreAlumno(nuevoNombre, alumnoAModificar)){
            LOG.info("Se ha cambiado de nombre al Alumno: "+alumnoAModificar.getExpediente()+" a "+nuevoNombre);
        }else{
            LOG.warn("No se ha podido actualizar el nombre del Alumno: "+alumnoAModificar.getExpediente()+" a "+nuevoNombre);
        }

        List<Alumno> alumnosEnBD = dbManager.getTodosAlumnos();
        if(alumnosEnBD.isEmpty()){
            LOG.warn("Noexiste ningun alumno guardado en la BD");
        }else{
            LOG.info("Listado de todos los alumnos en la BD");
            for(Alumno al: alumnosEnBD){
            LOG.info(al.toString());
        }
        }
        // Alumno al = dbManager.getAlumnoPorExpediente(101);
        // if(al != null){
        //     LOG.info("Recuperado alumno con expediente 101");
        // }else{
        //     LOG.info("No recuperado alumno con expediente 101");
        // }

        // Alumno al2 = dbManager.getAlumnoPorExpediente(102);
        // if(al2 != null){
        //     LOG.info("Recuperado alumno con expediente 102");
        // }else{
        //     LOG.info("No recuperado alumno con expediente 102");
        // }

        // if(dbManager.borrarAlumno(al)){
        //     LOG.info("Borrado el alumno ["+al+"]");
        // }

        // if(dbManager.getTodosAlumnos().isEmpty()){
        //     LOG.info("Las operaciones previas han sido tal y como esperabamos");
        // }
        
        if(dbManager.cerrar()){
            LOG.debug("Cerrada la BD correctamente");
        }
    }
}