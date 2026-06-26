package jarvis.atoms.primitives.booleans;

import java.util.ArrayList;

import jarvis.atoms.AbstractAtom;
import jarvis.atoms.BoolAtom;
import jarvis.atoms.ObjectAtom;
import jarvis.atoms.primitives.PrimitiveOperationAtom;
import jarvis.interpreter.JarvisInterpreter;

public class BoolPrimitiveNot extends PrimitiveOperationAtom {

    @Override
    protected void init() {
        argCount = 0;
    }

    @Override
    public String makeKey() {
        return "BoolPrimitiveNot";
    }

    @Override
    protected AbstractAtom execute(JarvisInterpreter ji, ObjectAtom self) {
        BoolAtom bool = (BoolAtom) self.message("value");

        boolean result = !bool.getValue();

        ArrayList<AbstractAtom> data = new ArrayList<AbstractAtom>();
        data.add(new BoolAtom(result));

        return new ObjectAtom((ObjectAtom) ji.getEnvironment().get("bool"), data, ji);
    }
}