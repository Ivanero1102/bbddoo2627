package es.ciudadescolar;

public class Direccion {
    private String calle;
    private int num;
    private int cp;

    public Direccion(String calle, int num, int cp) {
        this.calle = calle;
        this.num = num;
        this.cp = cp;
    }


    public String getCalle() {
        return calle;
    }
    public void setCalle(String calle) {
        this.calle = calle;
    }
    public int getNum() {
        return num;
    }
    public void setNum(int num) {
        this.num = num;
    }
    public int getCp() {
        return cp;
    }
    public void setCp(int cp) {
        this.cp = cp;
    }
    
    @Override
    public String toString() {
        return "Direccion [calle=" + calle + ", num=" + num + ", cp=" + cp + "]";
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((calle == null) ? 0 : calle.hashCode());
        result = prime * result + num;
        result = prime * result + cp;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Direccion other = (Direccion) obj;
        if (calle == null) {
            if (other.calle != null)
                return false;
        } else if (!calle.equals(other.calle))
            return false;
        if (num != other.num)
            return false;
        if (cp != other.cp)
            return false;
        return true;
    }
    
}
