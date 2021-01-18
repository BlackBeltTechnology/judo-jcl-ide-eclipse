package hu.blackbelt.judo.jcl.ide.eclipse.sirius.runtime.eef.ui;

import org.eclipse.emf.common.command.Command;
import org.eclipse.emf.common.util.URI;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EcorePackage;
import org.eclipse.emf.ecore.resource.Resource;
import org.eclipse.emf.ecore.util.EcoreUtil;
import org.eclipse.emf.ecore.util.EcoreUtil.Copier;
import org.eclipse.emf.ecore.xml.type.SimpleAnyType;
import org.eclipse.emf.ecore.xml.type.XMLTypeFactory;
import org.eclipse.emf.transaction.RecordingCommand;
import org.eclipse.emf.transaction.TransactionalEditingDomain;
import org.eclipse.emf.transaction.util.TransactionUtil;
import org.eclipse.xtext.Constants;
import org.eclipse.xtext.resource.IResourceFactory;
import org.eclipse.xtext.resource.XtextResource;
import org.eclipse.xtext.resource.XtextResourceSet;
import org.eclipse.xtext.ui.editor.embedded.IEditedResourceProvider;

import com.google.inject.Inject;
import com.google.inject.Injector;
import com.google.inject.Provider;
import com.google.inject.name.Named;

import hu.blackbelt.judo.meta.esm.namespace.Model;

public class JclSiriusEditedResourceProvider implements IEditedResourceProvider {

	@Inject
	private Provider<XtextResourceSet> resourceSetProvider;
	
	@Inject
	private IResourceFactory resourceFactory;
	
	@Inject
	@Named(Constants.FILE_EXTENSIONS)
	private String fileExtension;

	private EObject currentOperation;

	private XtextResourceSet resourceSet;

	private Resource modelCopyResource;

	private Resource selfPathResource;

	public JclSiriusEditedResourceProvider(EObject self, Injector injector) {
		this.currentOperation = self;
		injector.injectMembers(this);
	}
	
	@Override
	public XtextResource createResource() {
		resourceSet = this.resourceSetProvider.get();
		resourceSet.setClasspathURIContext(getClass());
		EObject model = getCurrentModelFromCurrentOperation();		
		createModelCopyResource(model);
		createSelfPathResource(model);
		XtextResource xtextResource = createXtextResource();
		addResources(resourceSet, modelCopyResource, selfPathResource, xtextResource);		
		
		return xtextResource;
	}

	private EObject getCurrentModelFromCurrentOperation() {
		EObject model = currentOperation;
		while (!(model.eContainer() == null || model instanceof Model)) {
			model = model.eContainer();
		}
		return model;
	}
	
	private void createModelCopyResource(EObject model) {
		modelCopyResource = this.resourceFactory.createResource(URI.createURI("model_synthetic"));
		Copier copier = new EcoreUtil.Copier(false, false);
		EObject modelCopy = copier.copy(model);
		copier.copyReferences();
		modelCopyResource .getContents().add(modelCopy);
	}

	private XtextResource createXtextResource() {
		XtextResource xtextResource = (XtextResource) this.resourceFactory
				.createResource(URI.createURI("jcl_synthetic." + this.fileExtension));
		return xtextResource;
	}

	private void createSelfPathResource(EObject model) {
		String fragmentPath = EcoreUtil.getRelativeURIFragmentPath(model, currentOperation);
		SimpleAnyType wrapper = XMLTypeFactory.eINSTANCE.createSimpleAnyType();
		wrapper.setInstanceType(EcorePackage.eINSTANCE.getEString());
		wrapper.setValue(fragmentPath);
		selfPathResource = this.resourceFactory.createResource(URI.createURI("path_synthetic"));
		selfPathResource.getContents().add(wrapper);
	}

	private void addResources(XtextResourceSet resourceSet, Resource modelResource, Resource selfPathResource,
			XtextResource xtextResource) {
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentOperation);
		domain.getCommandStack().execute(new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().add(xtextResource);
				resourceSet.getResources().add(modelResource);
				resourceSet.getResources().add(selfPathResource);
			}
		});
	}
	
	public Command refreshModel() {
		EObject model = getCurrentModelFromCurrentOperation();
		TransactionalEditingDomain domain = TransactionUtil.getEditingDomain(currentOperation);		
		Command command = new RecordingCommand(domain) {
			@Override
			protected void doExecute() {
				resourceSet.getResources().remove(modelCopyResource);
				resourceSet.getResources().remove(selfPathResource);
				createModelCopyResource(model);
				createSelfPathResource(model);
				resourceSet.getResources().add(modelCopyResource);
				resourceSet.getResources().add(selfPathResource);
			}
		};
		return command;		
	}

	public EObject getCurrentOperation() {
		return currentOperation;
	}

}
