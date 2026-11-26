package es.ciudadescolar;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.db4o.Db4oEmbedded;
import com.db4o.ObjectContainer;
import com.db4o.ObjectSet;

public class DboManager {
    private static final Logger LOG = LoggerFactory.getLogger(DboManager.class);
    private ObjectContainer db = null;
    private File ficheroDb = null;
    
    public DboManager(File fich, boolean overwrite){
        this.ficheroDb = fich;
        if(ficheroDb.exists() && overwrite){
            LOG.warn("Se procede a borrar la BD existente");
            ficheroDb.delete();
        }
        //Si existe abre la existente, si no, crea una nueva
        db= Db4oEmbedded.openFile(Db4oEmbedded.newConfiguration(), ficheroDb.getName());
        LOG.debug("Abierta la BD asociada al fichero [" + ficheroDb.getAbsolutePath() + "]");
    }

    public boolean cerrar(){
        if(db != null){
            db.close();
            LOG.debug("Cerrada correctamente la BD");
            return true;
        }
        LOG.warn("La BD no estaba disponible para su cierre");
        return false;
    }

    public boolean guardarAlumno(Alumno al){
        boolean estado = false;
        try {
            db.store(al);
            LOG.debug("Se ha guardado bien el alumno o el objeto alumo ["+al+"]");
            estado = true;
        } catch (Exception e) {
            LOG.error("Error durante el almacenamiento del objeto alumno ["+al+"]");
        }
        return estado;
    }

    //Recuperar todas las instancias de una determinada clase (Alumo)
    public List<Alumno> getTodosAlumnos(){
        return db.queryByExample(Alumno.class);
    }

    public Alumno getAlumnoPorExpediente(int expediente){

        //Cuando no quiera filtrar por un atributo fijare 'null'
        //En caso de tipos elementales, en nuestro caso númerico, el valor será 0
        Alumno plantilla = new Alumno(expediente, null, null);
        Alumno alumnoBuscado = null;

        //Esto me devolvera todos los alumnos con ese expediente completo, sin evaluar nombre ni instituto
        ObjectSet<Alumno> alumnosRecuperados = db.queryByExample(plantilla);
        
        if(alumnosRecuperados.isEmpty()){
            LOG.warn("El alumno consultado con expediente ["+expediente+"] no se ha localizado en la BD");
        }else{
            alumnoBuscado = alumnosRecuperados.next();
            LOG.debug("Alumno recuperado con expediente ["+expediente+"]");
        }
        return alumnoBuscado;
    }

    public List<Alumno> getAlumnoPorInstituto(String nomInstituto){

        //Cuando no quiera filtrar por un atributo fijare 'null'
        //En caso de tipos elementales, en nuestro caso númerico, el valor será 0
        Alumno plantilla = new Alumno(0, null, nomInstituto);

        //Esto me devolvera todos los alumnos con ese expediente completo, sin evaluar nombre ni instituto
        ObjectSet<Alumno> alumnosRecuperados = db.queryByExample(plantilla);
        
        if(alumnosRecuperados.isEmpty()){
            LOG.warn("El alumno consultado con expediente ["+nomInstituto+"] no se ha localizado en la BD");
        }else{
            LOG.debug("Alumno recuperado con expediente ["+nomInstituto+"]");
        }

        return alumnosRecuperados;
    }

    public boolean borrarAlumno(Alumno plantillaAlumno){
        
        boolean estado = false;
        ObjectSet<Alumno> alumnos = db.queryByExample(plantillaAlumno);

        if(alumnos.size() > 1){
            LOG.warn("Hay varios alumnos con esas caracteristicas. No se borra ninguno");
        }

        if(alumnos.size() == 1){
            Alumno alumnoABorrar = alumnos.next();
            db.delete(alumnoABorrar);
            LOG.debug("Se ha borrado correctamente el alumno indicado");
            estado = true;
        }

        if(alumnos.size() == 0){
            LOG.warn("No se ha enconrado el alumno a borrar");
        }

        return estado;
    }
}
