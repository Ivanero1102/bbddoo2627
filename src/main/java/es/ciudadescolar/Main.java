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

        Direccion direccionAlumno2 = new Direccion("Calle No existente", 1, 28100);
        Alumno alumno2 = new Alumno(103, "Juan Fernandez", "IES Ciudad Escolar", direccionAlumno2);

        Direccion direccionAlumno3 = new Direccion("Calle Inventada", 4, 28110);
        Alumno alumno3 = new Alumno(104, "Sofia Gallego", "IES Ciudad Escolar", direccionAlumno3);

        if(dbManager.guardarDosAlumno(alumno2, alumno3)){
            LOG.info("Guardado alumno ["+alumno2+"] y ["+alumno3+"]");
        }

        alumnosEnBD = dbManager.getTodosAlumnos();
        if(alumnosEnBD.isEmpty()){
            LOG.warn("Noexiste ningun alumno guardado en la BD");
        }else{
            LOG.info("Listado de todos los alumnos en la BD");
            for(Alumno al: alumnosEnBD){
                LOG.info(al.toString());
            }
        }


        Direccion direccionAlumno4 = new Direccion("Calle No existente 2", 4, 28102);
        Alumno alumno4 = new Alumno(105, "Paco Garcia", "IES Ciudad Escolar", direccionAlumno4);

        Direccion direccionAlumno5 = new Direccion("Calle Inventada 2", 2, 28105);
        Alumno alumno5 = new Alumno(106, "Andrea Martinez", "IES Ciudad Escolar", direccionAlumno5);

        if(dbManager.guardarDosAlumnoRollback(alumno4, alumno5)){
            LOG.info("Guardado alumno ["+alumno4+"] y ["+alumno5+"]");
        }

        alumnosEnBD = dbManager.getTodosAlumnos();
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