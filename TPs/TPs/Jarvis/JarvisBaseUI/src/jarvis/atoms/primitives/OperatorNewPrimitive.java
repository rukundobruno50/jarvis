package jarvis.atoms.primitives;

import jarvis.atoms.AbstractAtom;
import jarvis.atoms.ListAtom;
import jarvis.atoms.ObjectAtom;
import jarvis.interpreter.JarvisInterpreter;

import java.util.ArrayList;

public class OperatorNewPrimitive extends PrimitiveOperationAtom{

	/*
	 * Triche pour pouvoir avoir des arguments variables.
	 * Le nombre d'arguments n�cessaire est d�termin� par la taille
	 * de la liste des attributs de la classe qui cr�e l'instance.
	 */
	protected void init() {
		argCount = -1;
	}

	
	//H�RITAGE	
	/*
	 * Operator new. 
	 * Rien de bien myst�rieux: Lorsqu'on fabrique un objet
	 * il suffit de prendre les arguments re�us et de les copier
	 * un � un dans l'objet qu'on fabrique.
	 * Devient plus complexe si on h�rite les membres d'une autre classe.
	 * 
	 */
	@Override
	protected AbstractAtom execute(JarvisInterpreter ji,ObjectAtom self) {	

		ListAtom attributes = ObjectAtom.getAllAttributes(self);


		//Seule une classe peut faire new. Ramasser de la classe combien d'attributs �a prend.
		int expected = attributes.size();
		int received = ji.getArgCount();

		if (received != expected) {
			throw new IllegalArgumentException(
					"Operator new: Bad number of arguments. Expected " + expected + " got " + received);
		}

		ArrayList<AbstractAtom> data = new ArrayList<AbstractAtom>();

		for (int i = 0; i < expected; i++) {
			data.add(ji.getArg());
		}

		ObjectAtom res = new ObjectAtom(self, data,ji);

		return res;

	}

	@Override
	public String makeKey() {

		return "OperatorNewPrimitive";
	}

}
