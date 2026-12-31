import hudson.plugins.git.BranchSpec
import hudson.plugins.git.GitSCM
import hudson.plugins.git.UserRemoteConfig
import jenkins.model.Jenkins
import org.jenkinsci.plugins.workflow.job.WorkflowJob
import org.jenkinsci.plugins.workflow.cps.CpsScmFlowDefinition

def instance = Jenkins.get()
if (instance.getItem('reservations-ci') == null) {
    def job = instance.createProject(WorkflowJob, 'reservations-ci')
    def remote = new UserRemoteConfig('https://github.com/medyass-20/projet1_logiciel.git', null, null, null)
    def scm = new GitSCM([remote], [new BranchSpec('*/main')], false, [], null, null, [])
    job.definition = new CpsScmFlowDefinition(scm, 'Jenkinsfile')
    job.save()
}
