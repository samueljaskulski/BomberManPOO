public abstract class Item extends Entidade {
    public Item(int l, int c) { super(l, c); }
    public abstract void aplicar(Personagem p);

    public abstract char codigoOculto();

    public abstract char codigoVisivel();
}
