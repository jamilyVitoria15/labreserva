<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="raiz" value="${pageContext.request.contextPath}" />
<jsp:include page="/WEB-INF/jsp/fragmentos/cabecalho.jsp">
  <jsp:param name="titulo" value="Minhas reservas" />
</jsp:include>
<h1>Minhas reservas</h1>
<c:choose>
  <c:when test="${empty reservas}">
    <p>Você ainda não tem reservas.</p>
  </c:when>
  <c:otherwise>
    <table>
      <thead>
        <tr>
          <th>Laboratório</th><th>Data</th><th>Horário</th><th>Participantes</th>
          <th>Finalidade</th><th>Status</th><th></th>
        </tr>
      </thead>
      <tbody>
        <c:forEach var="r" items="${reservas}">
          <tr>
            <td><c:out value="${codigosLab[r.laboratorioId]}" /></td>
            <td>${r.data}</td>
            <td>${r.horaInicio} - ${r.horaFim}</td>
            <td>${r.participantes}</td>
            <td><c:out value="${r.finalidade}" /></td>
            <td>${r.status}</td>
            <td>
              <c:if test="${cancelaveis.contains(r.id)}">
                <form method="post" action="${raiz}/minhas-reservas">
                  <input type="hidden" name="id" value="${r.id}">
                  <button type="submit">Cancelar</button>
                </form>
              </c:if>
            </td>
          </tr>
        </c:forEach>
      </tbody>
    </table>
  </c:otherwise>
</c:choose>
<jsp:include page="/WEB-INF/jsp/fragmentos/rodape.jsp" />
