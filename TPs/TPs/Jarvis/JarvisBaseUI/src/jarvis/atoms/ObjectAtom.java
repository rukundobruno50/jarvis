package jarvis.atoms;

import jarvis.interpreter.JarvisInterpreter;

import java.util.ArrayList;

/*
 * Cette classe implante l'objet de base.
 * L'interpr�teur comprend un objet comme
 * une simple liste de valeurs.
 * L'organisation de ses donn�es est sp�cifi�e
 * par la classe. Celle-ci peut �tre retrouv�e
 * via le lien classReference.
 */
public class ObjectAtom extends AbstractAtom {

	/*
	 * Si vous ajoutez des champs � JarvisClass
	 * ces constantes doivent le refl�ter.
	 * Elles sont utilis�es pour retrouver
	 * les membres d'une classe.
	 * 
	 */
	public static final int ATTRIBUTE_FIELD =0;
	public static final int METHOD_FIELD =1;

	/*
	 * R�f�rence � la classe de cet objet.
	 */
	private ObjectAtom classReference;
	private ArrayList<AbstractAtom> values;

	//R�f�rence utile pour faire des reverse lookup
	private JarvisInterpreter ji;

	

	// Constructeur d'objet g�n�rique
	// Utilis� comme raccourci par les fonctions tricheuses.
	public ObjectAtom(ObjectAtom theClass, ArrayList<AbstractAtom> vals,JarvisInterpreter ji) {

		classReference = theClass;

		values = new ArrayList<AbstractAtom>();
		values.addAll(vals);

		this.ji=ji;
	}

	@Override
	public AbstractAtom interpretNoPut(JarvisInterpreter ji) {
		return this;
	}

	public ObjectAtom getJarvisClass() {
		return classReference;
	}

	
	//Cas sp�cial o� le selecteur n'est pas encore encapsul� dans un atome
	//Support� pour all�ger la syntaxe.
	public AbstractAtom message(String selector) {

		return message(new StringAtom(selector));
		
	}

	/*
	 * Gestion des messages :
	 * 1. attribut d'instance
	 * 2. variable de classe
	 * 3. méthode
	 */
	public AbstractAtom message(AbstractAtom selector) {

		// 1. Chercher dans les attributs d'instance, incluant les attributs h�rit�s.
		int pos = findAttributePosition(classReference, selector);

		if (pos != -1) {
			return values.get(pos);
		}

		// 2. Chercher dans les variables de classe, incluant celles h�rit�es.
		AbstractAtom classVariable = findClassVariable(classReference, selector);

		if (classVariable != null) {
			return classVariable;
		}

		// 3. Chercher dans les m�thodes, incluant celles h�rit�es.
		AbstractAtom method = findMethod(classReference, selector);

		if (method == null) {
			return new StringAtom("ComprendPas " + selector);
		}

		return method;
	}

	/*
	 * Mutateur universel.
	 * Il modifie d'abord un attribut d'instance.
	 * Si l'attribut n'existe pas, il essaie de modifier une variable de classe.
	 */
	public AbstractAtom setAttribute(AbstractAtom selector, AbstractAtom newValue) {

		// 1. Tenter de modifier un attribut d'instance.
		int pos = findAttributePosition(classReference, selector);

		if (pos != -1) {
			values.set(pos, newValue);
			return newValue;
		}

		// 2. Sinon, tenter de modifier une variable de classe.
		DictionnaryAtom classVariables = findClassVariableDictionary(classReference, selector);

		if (classVariables != null) {
			classVariables.put(selector.makeKey(), newValue);
			return newValue;
		}

		return new StringAtom("ComprendPas " + selector);
	}

	/*
	 * Recherche une m�thode dans la classe courante,
	 * puis dans les super-classes.
	 */
	private AbstractAtom findMethod(ObjectAtom currentClass, AbstractAtom selector) {

		while (currentClass != null) {

			DictionnaryAtom methods = (DictionnaryAtom) currentClass.values.get(METHOD_FIELD);
			AbstractAtom res = methods.get(selector.makeKey());

			if (res != null) {
				return res;
			}

			currentClass = getSuperClass(currentClass);
		}

		return null;
	}

	/*
	 * Recherche une variable de classe.
	 * On commence par la classe actuelle.
	 * Si elle ne contient pas la variable, on monte dans les parents.
	 */
	private AbstractAtom findClassVariable(ObjectAtom currentClass, AbstractAtom selector) {

		DictionnaryAtom dictionary = findClassVariableDictionary(currentClass, selector);

		if (dictionary == null) {
			return null;
		}

		return dictionary.get(selector.makeKey());
	}

	/*
	 * Retourne le dictionnaire qui contient la variable de classe demand�e.
	 * C'est utile pour le mutateur, parce qu'il doit modifier la bonne classe.
	 */
	private DictionnaryAtom findClassVariableDictionary(ObjectAtom currentClass, AbstractAtom selector) {

		while (currentClass != null) {

			DictionnaryAtom classVariables =
					(DictionnaryAtom) currentClass.values.get(CLASS_VARIABLE_FIELD);

			AbstractAtom res = classVariables.get(selector.makeKey());

			if (res != null) {
				return classVariables;
			}

			currentClass = getSuperClass(currentClass);
		}

		return null;
	}

	/*
	 * Recherche la position d'un attribut dans la liste aplatie des valeurs.
	 * L'ordre utilis� est : attributs des parents, puis attributs de l'enfant.
	 */
	private int findAttributePosition(ObjectAtom currentClass, AbstractAtom selector) {

		if (currentClass == null) {
			return -1;
		}

		ObjectAtom superClass = getSuperClass(currentClass);

		if (superClass != null) {
			int posInParent = findAttributePosition(superClass, selector);

			if (posInParent != -1) {
				return posInParent;
			}
		}

		int offset = 0;

		if (superClass != null) {
			offset = countAllAttributes(superClass);
		}

		ListAtom attributes = (ListAtom) currentClass.values.get(ATTRIBUTE_FIELD);
		int localPos = attributes.find(selector);

		if (localPos != -1) {
			return offset + localPos;
		}

		return -1;
	}

	/*
	 * Retourne la super-classe d'une classe Jarvis.
	 */
	private static ObjectAtom getSuperClass(ObjectAtom currentClass) {

		if (currentClass == null) {
			return null;
		}

		AbstractAtom parent = currentClass.values.get(SUPER_CLASS_FIELD);

		if (parent instanceof ObjectAtom) {
			return (ObjectAtom) parent;
		}

		return null;
	}

	/*
	 * Compte tous les attributs h�rit�s par une classe.
	 */
	private static int countAllAttributes(ObjectAtom currentClass) {

		if (currentClass == null) {
			return 0;
		}

		ObjectAtom superClass = getSuperClass(currentClass);

		int count = 0;

		if (superClass != null) {
			count += countAllAttributes(superClass);
		}

		ListAtom attributes = (ListAtom) currentClass.values.get(ATTRIBUTE_FIELD);
		count += attributes.size();

		return count;
	}

	/*
	 * Retourne la liste compl�te des attributs h�rit�s.
	 * Cette m�thode est utilis�e par OperatorNewPrimitive.
	 */
	public static ListAtom getAllAttributes(ObjectAtom currentClass) {

		ListAtom result = new ListAtom();
		addAllAttributes(currentClass, result);
		return result;
	}

	private static void addAllAttributes(ObjectAtom currentClass, ListAtom result) {

		if (currentClass == null) {
			return;
		}

		ObjectAtom superClass = getSuperClass(currentClass);

		if (superClass != null) {
			addAllAttributes(superClass, result);
		}

		ListAtom attributes = (ListAtom) currentClass.values.get(ATTRIBUTE_FIELD);

		for (int i = 0; i < attributes.size(); i++) {
			result.add(attributes.get(i));
		}
	}

	public void setClass(ObjectAtom theClass) {
		classReference = theClass;
	}

	
	
	//Surtout utile pour l'affichage dans ce cas-ci...
	@Override
	public String makeKey() {
		String s="";
		int i=0;

		s += "\""+ji.getEnvironment().reverseLookup(classReference)+"\":";

		ListAtom allAttributes = getAllAttributes(classReference);

		for (AbstractAtom atom : values) {

			s=" " + allAttributes.get(i).makeKey()+":";

			if (atom instanceof ClosureAtom) {
				s+=atom;
			}else{
				s+=atom.makeKey();
			}

			i++;
		}

		return s;
	}

	public String findClassName(JarvisInterpreter ji){

		return ji.getEnvironment().reverseLookup(classReference);

	}

}
