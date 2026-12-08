<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Laboratórios" />
</jsp:include>
<h1>Laboratórios</h1>
<table>
  <thead>
    <tr><th>Código</th><th>Nome</th><th>Capacidade</th><th>Recursos</th><th>Ativo</th><th></th></tr>
  </thead>
  <tbody>
    <c:forEach var="lab" items="${laboratorios}">
      <tr>
        <td><c:out value="${lab.codigo}" /></td>
        <td><c:out value="${lab.nome}" /></td>
        <td>${lab.capacidade}</td>
        <td><c:out value="${lab.recursos}" /></td>
        <td>${lab.ativo ? 'Sim' : 'Não'}</td>
        <td><a href="${raiz}/admin/laboratorios?editar=${lab.id}">Editar</a></td>
      </tr>
    </c:forEach>
  </tbody>
</table>

<h2>${empty formLab.id ? 'Novo laboratório' : 'Editar laboratório'}</h2>
<form method="post" action="${raiz}/admin/laboratorios">
  <input type="hidden" name="id" value="${formLab.id}">

  <label for="codigo">Código (ex.: LAB01)</label>
  <input type="text" id="codigo" name="codigo" maxlength="20" value="<c:out value='${formLab.codigo}' />" required>

  <label for="nome">Nome</label>
  <input type="text" id="nome" name="nome" maxlength="100" value="<c:out value='${formLab.nome}' />" required>

  <label for="capacidade">Capacidade</label>
  <input type="number" id="capacidade" name="capacidade" min="1"
         value="${formLab.capacidade > 0 ? formLab.capacidade : ''}" required>

  <label for="recursos">Recursos</label>
  <input type="text" id="recursos" name="recursos" maxlength="255" value="<c:out value='${formLab.recursos}' />">

  <label>
    <input type="checkbox" name="ativo" value="1" ${formLab.ativo ? 'checked' : ''}>
    Laboratório ativo
  </label>

  <button type="submit">Salvar</button>
</form>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
