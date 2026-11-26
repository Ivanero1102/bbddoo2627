package es.ciudadescolar;

import java.io.File;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Main {
    private static final Logger LOG = LoggerFactory.getLogger(Main.class);
    public static void main(String[] args) {
        
        DboManager dbManager = new DboManager(new File("alumnos.db4o"), true);

        Alumno alumno1 = new Alumno(101, "Paco Sanz", "IES Ciudad Escolar");
       
        if(dbManager.guardarAlumno(alumno1)){
            LOG.info("Guardado alumno ["+alumno1+"]");
        }

        Alumno al = dbManager.getAlumnoPorExpediente(101);
        if(al != null){
            LOG.info("Recuperado alumno con expediente 101");
        }else{
            LOG.info("No recuperado alumno con expediente 101");
        }

        Alumno al2 = dbManager.getAlumnoPorExpediente(102);
        if(al2 != null){
            LOG.info("Recuperado alumno con expediente 102");
        }else{
            LOG.info("No recuperado alumno con expediente 102");
        }

        if(dbManager.borrarAlumno(al)){
            LOG.info("Borrado el alumno ["+al+"]");
        }

        if(dbManager.getTodosAlumnos().isEmpty()){
            LOG.info("Las operaciones previas han sido tal y como esperabamos");
        }

        if(dbManager.cerrar()){
            LOG.debug("Cerrada la BD correctamente");
        }
    }
}