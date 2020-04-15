package hu.blackbelt.judo.jcl.ide.eclipse.sirius.model;

import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;

public class ResourceHelper {

	public static EObject getCurrentElem(EObject jclElem) {
		EObject modelRoot = getModel(jclElem);
		Resource pathResource = jclElem.eResource().getResourceSet().getResource(URI.createURI("self_path_synthetic"), false);
		EObject wrapper = pathResource.getEObject("/");
		String path = (String) wrapper.eGet(wrapper.eClass().getEStructuralFeature("value"));
		return EcoreUtil.getEObject(modelRoot, path);
	}
	
	public static EObject getModel(EObject jclElem) {
		Resource modelResource = jclElem.eResource().getResourceSet().getResource(URI.createURI("model_synthetic"), false);
		return modelResource.getEObject("/");
	}
	
}
