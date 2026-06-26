package jarvis.atoms.primitives.booleans;

import jarvis.atoms.AbstractAtom;
import jarvis.atoms.BoolAtom;
import jarvis.atoms.ObjectAtom;
import jarvis.atoms.primitives.PrimitiveOperationAtom;
import jarvis.interpreter.JarvisInterpreter;

public abstract class BoolPrimitiveOperation extends PrimitiveOperationAtom {

    protected abstract AbstractAtom calculateResult(JarvisInterpreter ji, BoolAtom val1, BoolAtom val2);

    @Override
    protected AbstractAtom execute(JarvisInterpreter ji, ObjectAtom self) {
        BoolAtom bool1 = (BoolAtom) self.message("value");

        AbstractAtom arg2 = ji.getArg();
        BoolAtom bool2;

        if (arg2 instanceof BoolAtom) {
            bool2 = (BoolAtom) arg2;
        }
        else if (arg2 instanceof ObjectAtom) {
            AbstractAtom res = ((ObjectAtom) arg2).message("value");

            if (res instanceof BoolAtom) {
                bool2 = (BoolAtom) res;
            } else {
                throw new IllegalArgumentException(makeKey() + ": argument does not contain a boolean value");
            }
        }
        else {
            throw new IllegalArgumentException(makeKey() + ": wrong argument type");
        }

        return calculateResult(ji, bool1, bool2);
    }
}