import jenkins.model.*
import hudson.security.*

def instance = Jenkins.getInstance()

// Only run if security not already configured
if (instance.getSecurityRealm() == null || !(instance.getSecurityRealm() instanceof HudsonPrivateSecurityRealm)) {

  println "--> Creating local users and enabling matrix-based security"

  // Create local security realm
  def hudsonRealm = new HudsonPrivateSecurityRealm(false)
  // Default admin user (can use env for better security)
  hudsonRealm.createAccount("admin","AdminPassword123")
  // Non-admin user for the pipeline
  hudsonRealm.createAccount("non-admin","NonAdminPass123")

  instance.setSecurityRealm(hudsonRealm)

  // Use Matrix-based strategy for fine-grained permissions
  def strategy = new GlobalMatrixAuthorizationStrategy()

  // admin: full admin
  strategy.add(Jenkins.ADMINISTER, "admin")

  // Non Admin user: limited permissions needed to checkout and build jobs
  // grant read and build permissions (add more if pipeline needs)
  strategy.add(Jenkins.READ, "non-admin")
  strategy.add(hudson.model.Item.BUILD, "non-admin")
  strategy.add(hudson.model.Item.READ, "non-admin")

  instance.setAuthorizationStrategy(strategy)
  instance.save()

  println "--> Security initialization done"
} else {
  println "--> Security already configured, skipping init script"
}
