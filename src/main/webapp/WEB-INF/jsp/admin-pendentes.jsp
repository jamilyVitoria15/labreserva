<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Reservas pendentes" />
</jsp:include>
<h1>Reservas pendentes</h1>
<c:choose>
  <c:when test="${empty reservas}">
    <p>Não há reservas pendentes.</p>
  </c:when>
  <c:otherwise>
    <table>
      <thead>
        <tr>
          <th>Solicitante</th><th>Laboratório</th><th>Data</th><th>Horário</th>
          <th>Participantes</th><th>Finalidade</th><th></th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="r" items="${reservas}">
          <tr>
            <td><c:out value="${nomesUsuarios[r.usuarioId]}" /></td>
            <td><c:out value="${codigosLab[r.laboratorioId]}" /></td>
            <td>${r.data}</td>
            <td>${r.horaInicio} - ${r.horaFim}</td>
            <td>${r.participantes}</td>
            <td><c:out value="${r.finalidade}" /></td>
            <td>
              <form method="post" action="${raiz}/admin/pendentes">
                <input type="hidden" name="id" value="${r.id}">
                <button type="submit">Aprovar</button>
              </form>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
