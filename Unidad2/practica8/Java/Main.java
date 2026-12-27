import controller.SimulacionController;
import controller.Verificacion;
import graficas.SimulacionView;
import java.awt.EventQueue;
import java.nio.file.Path;
import javax.swing.UIManager;
import models.ResultadosRepository;
import models.SimulacionModel;

public final class Main {
    public static void main(String[] args) {
        if (args.length > 0 && "--verificar".equals(args[0])) {
            try {
                Verificacion.main(new String[0]);
            } catch (Exception error) {
                error.printStackTrace();
                System.exit(1);
            }
            return;
        }
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorado) {
            UIManager.put("Button.focus", new java.awt.Color(0, 0, 0, 0));
        }
        EventQueue.invokeLater(() -> {
            Path base = Path.of("resultados").toAbsolutePath();
            SimulacionModel modelo = new SimulacionModel();
            SimulacionView vista = new SimulacionView();
            ResultadosRepository repositorio =
                    new ResultadosRepository(base.resolve("resultados"));
            SimulacionController controlador = new SimulacionController(
                    modelo, vista, repositorio, base.resolve("graficas"));
            controlador.iniciar();
            vista.setVisible(true);
        });
    }
}
