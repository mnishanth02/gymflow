package in.gymflow.tenancy;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.server.ResponseStatusException;

public class TenantContextFilter extends OncePerRequestFilter {

	private final TenantContextHolder tenantContextHolder;

	private final TenancyProperties tenancyProperties;

	public TenantContextFilter(TenantContextHolder tenantContextHolder, TenancyProperties tenancyProperties) {
		this.tenantContextHolder = tenantContextHolder;
		this.tenancyProperties = tenancyProperties;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		try {
			TenantContext tenantContext;
			try {
				tenantContext = new TenantContext(
						this.readUuidHeader(request, this.tenancyProperties.getHeaders().getOrganizationId()),
						this.readUuidHeader(request, this.tenancyProperties.getHeaders().getGymId()));
			}
			catch (ResponseStatusException exception) {
				response.sendError(exception.getStatusCode().value(), exception.getReason());
				return;
			}

			if (tenantContext.hasScope()) {
				this.tenantContextHolder.setCurrentTenant(tenantContext);
			}

			filterChain.doFilter(request, response);
		}
		finally {
			this.tenantContextHolder.clear();
		}
	}

	private UUID readUuidHeader(HttpServletRequest request, String headerName) {
		String rawValue = request.getHeader(headerName);
		if (!StringUtils.hasText(rawValue)) {
			return null;
		}

		try {
			return UUID.fromString(rawValue);
		}
		catch (IllegalArgumentException exception) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Invalid tenant header '" + headerName + "'", exception);
		}
	}

}
