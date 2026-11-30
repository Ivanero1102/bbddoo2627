package es.ciudadescolar;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.db4o.Db4oEmbedded;
import com.db4o.ObjectContainer;
import com.db4o.ObjectSet;
import com.db4o.config.EmbeddedConfiguration;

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
        //db= Db4oEmbedded.openFile(Db4oEmbedded.newConfiguration(), ficheroDb.getName());
        EmbeddedConfiguration config = Db4oEmbedded.newConfiguration();

        // db4o solo guarda los atributos directos del objeto pasado al metodo store()
        // si disponemos de objetos que tienen a su vez colecciones u objetos de otras clases como atributos
        // habra que ampliar el nivel de profundidad de las actualizaciones
        config.common().updateDepth(3); 
        db = Db4oEmbedded.openFile(config, ficheroDb.getName());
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
            commit();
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
        Alumno plantilla = new Alumno(expediente, null, null, null);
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
        Alumno plantilla = new Alumno(0, null, nomInstituto, null);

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
            commit(); // el borrado debe ser independiente del resto de nuestras acciones
            LOG.debug("Se ha borrado correctamente el alumno indicado");
            estado = true;
        }

        if(alumnos.size() == 0){
            LOG.warn("No se ha enconrado el alumno a borrar");
        }

        return estado;
    }

    public boolean modificarNombreAlumno(String nuevoNombre, Alumno plantillaAlumno){
        /* Para realizar la actualizacion
            1 - Localizar la instancia de la BD a modificar
            2 - Fijarle el nuevo valor a su nombre
            3 - guardarlo de nuevo a la BD
            Nota: Si esta operacion es independiente del resto (quiero que se gestione
                en su propia transacción), tendremos que hacer commit o rollback
         */

        boolean estado = false;

        ObjectSet<Alumno> alumnosLocalizados = db.queryByExample(plantillaAlumno);

        if (alumnosLocalizados.isEmpty()){
            LOG.warn("No existen alumnos guardados con esas caracteristicas");
            return estado;
        }
        if(alumnosLocalizados.size() > 1){
            LOG.warn("Existen vario alumnos guardados con esas caracteristicas. No se actualiza ninguno");
            return estado;
        }

        try {
            Alumno alumnoAModificar = alumnosLocalizados.next();
            alumnoAModificar.setNombre(nuevoNombre);
            db.store(alumnoAModificar);
            commit();
            estado = true;
        } catch (Exception e) {
            LOG.error("Error durante la actualizacion del nombre del Alumno: " + e.getMessage());
            rollback();
        }

        return estado;
    }

    public void commit(){
        if(db != null){
            db.commit();
            LOG.debug("Se ha realizado commit de las acciones pendientes");
        }
    }

    public void rollback(){
        if(db != null){
            db.commit();
            LOG.debug("Se ha realizado rollback de las acciones pendientes");
        }
    }


    /**
     * Crear un metodo que guarde transaccionalmente dos alumnos
     */
    public boolean guardarDosAlumno(Alumno al1, Alumno al2){
        boolean estado = false;
        try {
            db.store(al1);
            db.store(al2);
            commit();
            LOG.debug("Se ha guardado bien el alumno o el objeto alumo ["+al1+"] y ["+al2+"]");
            estado = true;
        } catch (Exception e) {
            rollback();
            LOG.error("Error durante el almacenamiento del objeto alumno ["+al1+"] y ["+al2+"]" + e.getMessage());
        }
        return estado;
    }

    /**
     * Crear un segundo metodo que guarde transaccionalmente dos alumnos y evidenciar el rollback:
     * Antes del commit correspondiente podriamos disparar una excepcion:
     * throw new RunTimeEsception("Error inventado")
     */
     public boolean guardarDosAlumnoRollback(Alumno al1, Alumno al2){
        boolean estado = false;
        try {
            db.store(al1);
            db.store(al2);
            commit();

            throw new RuntimeException("Error inventado");
            // LOG.debug("Se ha guardado bien el alumno o el objeto alumo ["+al1+"] y ["+al2+"]");
            // estado = true;
        } catch (Exception e) {
            rollback();
            LOG.error("Error durante el almacenamiento del objeto alumno ["+al1+"] y ["+al2+"] " + e.getMessage());
        }
        return estado;
    }
}
