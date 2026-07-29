package jarvis.atoms.primitives;

import jarvis.atoms.AbstractAtom;
import jarvis.atoms.ObjectAtom;
import jarvis.interpreter.JarvisInterpreter;

public class OperatorSetFunction extends PrimitiveOperationAtom {

    @Override
    protected void init() {
        argCount = 2;
    }

    @Override
    protected AbstractAtom execute(JarvisInterpreter ji, ObjectAtom self) {

        // Premier argument : le nom de l'attribut à modifier.
        AbstractAtom attributeName = ji.getArg();

        // Deuxième argument : la nouvelle valeur.
        AbstractAtom newValue = ji.getArg();

        // On demande à l'objet courant de modifier son attribut.
        return self.setAttribute(attributeName, newValue);
    }

    @Override
    public String makeKey() {
        return "OperatorSetFunction";
    }
}