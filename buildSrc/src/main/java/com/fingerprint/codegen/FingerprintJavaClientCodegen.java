package com.fingerprint.codegen;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import org.openapitools.codegen.CodegenOperation;
import org.openapitools.codegen.CodegenResponse;
import org.openapitools.codegen.TemplateManager;
import org.openapitools.codegen.api.TemplatePathLocator;
import org.openapitools.codegen.languages.JavaClientCodegen;
import org.openapitools.codegen.model.ModelMap;
import org.openapitools.codegen.model.OperationsMap;
import org.openapitools.codegen.templating.GeneratorTemplateContentLocator;
import org.openapitools.codegen.templating.TemplateManagerOptions;

/**
 * The customized Java client generator for the Fingerprint java-sdk.
 *
 * <p>The customizations include:
 * 
 * <ul>
 * <li>Every 4xx/5xx response whose schema is not {@code ErrorResponse} gets an exception class in
 * the invoker package, named after the model with a trailing {@code Error} replaced by {@code
 * Exception}. Operations that declare such responses pass a status-code map of exception
 * factories to {@code ApiClient.invokeAPI}.</li>
 * </ul>
 */
public class FingerprintJavaClientCodegen extends JavaClientCodegen {
  static final String ERROR_RESPONSE = "ErrorResponse";
  static final String ERROR_EXCEPTION_TEMPLATE = "errorException.mustache";

  /** Error models seen in operations, by model name, sorted for stable output. */
  private final Map<String, ErrorModel> errorModels = new TreeMap<>();

  @Override
  public String getName() {
    return "fingerprint-java";
  }

  @Override
  public OperationsMap postProcessOperationsWithModels(
      OperationsMap objs, List<ModelMap> allModels) {
    OperationsMap result = super.postProcessOperationsWithModels(objs, allModels);
    String classname = result.getOperations().getClassname();
    TreeSet<String> imports = new TreeSet<>();

    for (CodegenOperation operation : result.getOperations().getOperation()) {
      List<Map<String, Object>> exceptions = new ArrayList<>();
      Map<String, Map<String, Object>> exceptionTypes = new LinkedHashMap<>();

      for (CodegenResponse response : operation.responses) {
        if (!(response.is4xx || response.is5xx)
            || response.baseType == null
            || ERROR_RESPONSE.equals(response.baseType)) {
          continue;
        }
        if (!response.code.matches("\\d{3}")) {
          throw new IllegalStateException(
              "Typed error responses need an exact status code, got '"
                  + response.code
                  + "' in "
                  + operation.operationId);
        }

        ErrorModel model =
            errorModels.computeIfAbsent(response.baseType, ErrorModel::new);
        model.thrownBy.add(throwSite(classname, operation.operationId, response.code));

        Map<String, Object> entry = model.toTemplateData();
        entry.put("code", response.code);
        exceptions.add(entry);
        exceptionTypes.putIfAbsent(model.exception, model.toTemplateData());
        imports.add(model.exception);
      }

      if (!exceptions.isEmpty()) {
        operation.vendorExtensions.put("x-fp-error-exceptions", exceptions);
        operation.vendorExtensions.put(
            "x-fp-error-exception-types", new ArrayList<>(exceptionTypes.values()));
        operation.vendorExtensions.put(
            "x-fp-error-factories", toConstantName(operation.operationId) + "_ERROR_FACTORIES");
      }
    }

    if (!imports.isEmpty()) {
      result.put("fpErrorExceptionImports", new ArrayList<>(imports));
    }
    return result;
  }

  @Override
  public Map<String, Object> postProcessSupportingFileData(Map<String, Object> objs) {
    Map<String, Object> result = super.postProcessSupportingFileData(objs);
    if (errorModels.isEmpty()) {
      return result;
    }

    TemplateManager templateManager =
        new TemplateManager(
            new TemplateManagerOptions(false, false),
            getTemplatingEngine(),
            new TemplatePathLocator[] {new GeneratorTemplateContentLocator(this)});
    String invokerFolder =
        outputFolder()
            + File.separator
            + sourceFolder
            + File.separator
            + invokerPackage.replace('.', File.separatorChar);

    for (ErrorModel model : errorModels.values()) {
      Map<String, Object> bundle = new HashMap<>(result);
      bundle.put("fpErrorModel", model.model);
      bundle.put("fpErrorException", model.exception);
      bundle.put("fpErrorField", model.field);
      bundle.put("fpErrorGetter", model.getter);
      bundle.put("fpErrorThrownBy", model.thrownBy);
      bundle.put("fpErrorSerialVersionUID", serialVersionUID(model));
      File target = new File(invokerFolder, model.exception + ".java");
      try {
        templateManager.write(bundle, ERROR_EXCEPTION_TEMPLATE, target);
      } catch (IOException e) {
        throw new UncheckedIOException("Could not write " + target, e);
      }
    }
    return result;
  }

  /**
   * A stable serialVersionUID: the first 8 bytes of a SHA-256 digest of the exception's fully
   * qualified name and its model field. Regenerating gives the same value; it changes only if the
   * class's shape does.
   */
  private String serialVersionUID(ErrorModel model) {
    String shape =
        invokerPackage
            + "."
            + model.exception
            + " extends "
            + invokerPackage
            + ".ApiException { "
            + modelPackage
            + "."
            + model.model
            + " "
            + model.field
            + "; }";
    try {
      byte[] digest =
          MessageDigest.getInstance("SHA-256").digest(shape.getBytes(StandardCharsets.UTF_8));
      return Long.toString(ByteBuffer.wrap(digest).getLong());
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("SHA-256 is not available", e);
    }
  }

  private static Map<String, Object> throwSite(String classname, String operationId, String code) {
    Map<String, Object> site = new HashMap<>();
    site.put("classname", classname);
    site.put("operationId", operationId);
    site.put("code", code);
    return site;
  }

  /** {@code submitEventFraudLabels} becomes {@code SUBMIT_EVENT_FRAUD_LABELS}. */
  static String toConstantName(String operationId) {
    return operationId.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase();
  }

  /** {@code LabelSubmissionRejectedError} becomes {@code LabelSubmissionRejectedException}. */
  static String toExceptionName(String model) {
    String base = model.endsWith("Error") ? model.substring(0, model.length() - 5) : model;
    return base + "Exception";
  }

  private static final class ErrorModel {
    final String model;
    final String exception;
    final String field;
    final String getter;
    final List<Map<String, Object>> thrownBy = new ArrayList<>();

    ErrorModel(String model) {
      this.model = model;
      this.exception = toExceptionName(model);
      this.field = Character.toLowerCase(model.charAt(0)) + model.substring(1);
      this.getter = "get" + model;
    }

    Map<String, Object> toTemplateData() {
      Map<String, Object> data = new HashMap<>();
      data.put("model", model);
      data.put("exception", exception);
      data.put("getter", getter);
      return data;
    }
  }
}
