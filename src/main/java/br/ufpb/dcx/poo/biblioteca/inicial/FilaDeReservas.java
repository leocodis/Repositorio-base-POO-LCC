package br.ufpb.dcx.poo.biblioteca.inicial;

import br.ufpb.dcx.poo.biblioteca.contrato.ReservaView;
import java.util.ArrayList;
import java.util.List;

/** Composição: a lista privada mantém a ordem de chegada e o histórico. */
final class FilaDeReservas {
    private final List<Reserva> reservas = new ArrayList<>();
    void adicionar(Reserva reserva) { reservas.add(reserva); }
    List<Reserva> todas() { return List.copyOf(reservas); }
    boolean possuiAtiva(Usuario usuario) {
        for (Reserva r : reservas) if (r.ativa() && r.usuario() == usuario) return true;
        return false;
    }
    void destinar(Exemplar exemplar) {
        for (Reserva r : reservas) {
            if (r.aguardando()) { exemplar.reservarPara(r); return; }
        }
        exemplar.liberar();
    }
    void cancelar(Reserva reserva) {
        Exemplar exemplar = reserva.separado();
        reserva.cancelar();
        if (exemplar != null) destinar(exemplar);
    }
    void cancelarDoUsuario(Usuario usuario) {
        // Primeiro retira todas as reservas desse usuário, depois redistribui.
        List<Exemplar> liberados = new ArrayList<>();
        for (Reserva r : reservas) {
            if (r.ativa() && r.usuario() == usuario) {
                if (r.separado() != null) liberados.add(r.separado());
                r.cancelar();
            }
        }
        for (Exemplar e : liberados) destinar(e);
    }
    List<ReservaView> visoes() {
        List<ReservaView> resultado = new ArrayList<>();
        for (Reserva r : reservas) if (r.ativa()) resultado.add(r.paraView(resultado.size() + 1));
        return resultado;
    }
}
